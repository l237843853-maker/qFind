export const calculateAge = (birthdayStr) => {
  if (!birthdayStr) return 0;
  const birthday = new Date(birthdayStr);
  const today = new Date();
  
  let age = today.getFullYear() - birthday.getFullYear();
  const monthDiff = today.getMonth() - birthday.getMonth();
  
  // 如果当前月份/日期还没到生日，年龄减1
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthday.getDate())) {
    age--;
  }
  return age > 0 ? age : 0;
};

/**
 * 格式化日期：将数组转为后端字符串
 * @param {Array} dateArray ['2025/01', '2026/01']
 * @returns {String} "2025/01-2026/01"
 */
export const formatRangeToStr = (dateArray) => {
  if (Array.isArray(dateArray) && dateArray.length === 2) {
    return dateArray.join('-');
  }
  return "";
};