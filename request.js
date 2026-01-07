import axios from 'axios'
import { ElMessage } from 'element-plus'

// 1. 创建一个 Map 来存储每个请求的取消函数
const pendingMap = new Map();

/**
 * 生成唯一的请求 key
 */
const getRequestKey = (config) => {
    return [config.method, config.url, JSON.stringify(config.params), JSON.stringify(config.data)].join('&');
};

const removePending = (config) => {
    const key = getRequestKey(config);
    if (pendingMap.has(key)) {
        const cancel = pendingMap.get(key);
        cancel('Operation canceled by the user.'); // 执行取消
        pendingMap.delete(key);
    }
};

const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 5000
})

// 请求拦截器
request.interceptors.request.use(
    config => {
        removePending(config);
        config.cancelToken = new axios.CancelToken((c) => {
            pendingMap.set(getRequestKey(config), c);
        });
        const token = localStorage.getItem('token');
        if(token){
            config.headers.Authorization = token;
        }
        console.log('>>> 正在发送请求:', config.method.toUpperCase(), config.url)
        return config 
    },
    error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
    response => {
        
        removePending(response.config);
        return response;
    },
    error => {
        
        if (axios.isCancel(error)) {
            console.log('请求被主动取消:', error.message);
            return new Promise(() => {}); 
        }
        if(error.response && error.response.status === 401){
            ElMessage.error('登录已过期，请重新登录')
            localStorage.removeItem('token');
            localStorage.removeItem('role');
            localStorage.removeItem('userInfo');
            window.location.href = '/login';
            return Promise.reject(error);
        }
        removePending(error.config || {});
        console.error('网络请求出错：', error.message)
        ElMessage.error('无法连接后端服务，请确认端口 8080 已启动')
        return Promise.reject(error)
    }
)

export default request