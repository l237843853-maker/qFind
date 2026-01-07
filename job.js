import request from '@/utils/request';  
//岗位筛选
export const fetchJobsByFilter = (filters) => {
  return request.post('/job/filter', filters);  
};

export const listPublicJobs = (query) => {
  return request({
    url: '/api/job/list/public', 
    params: query 
  })
}
export const  applyJob = (data) => {
  return request({
    url: '/api/job/apply',
    method: 'post',
    data: data 
  })
}
