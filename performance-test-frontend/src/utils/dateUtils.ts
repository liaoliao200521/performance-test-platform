/**
 * 时间处理工具函数
 */

/**
 * 格式化日期时间
 * @param date 日期字符串或Date对象
 * @param format 格式化字符串，如 'YYYY-MM-DD HH:mm:ss'
 * @returns 格式化后的日期时间字符串
 */
export function formatDateTime(date: string | Date | undefined | null, format: string = 'YYYY-MM-DD HH:mm:ss'): string {
  // 处理空值或无效值
  if (!date || date === 'null' || date === 'undefined') return ''
  
  let dateObj: Date
  
  try {
    if (typeof date === 'string') {
      // 处理ISO 8601格式的时间字符串
      dateObj = new Date(date)
    } else if (date instanceof Date) {
      dateObj = date
    } else {
      // 如果是其他类型，尝试转换为字符串再处理
      dateObj = new Date(String(date))
    }
    
    // 检查日期是否有效
    if (isNaN(dateObj.getTime())) {
      return ''
    }
  } catch (error) {
    // 如果创建Date对象时出错，返回空字符串
    return ''
  }
  
  try {
    const year = dateObj.getFullYear()
    const month = String(dateObj.getMonth() + 1).padStart(2, '0')
    const day = String(dateObj.getDate()).padStart(2, '0')
    const hours = String(dateObj.getHours()).padStart(2, '0')
    const minutes = String(dateObj.getMinutes()).padStart(2, '0')
    const seconds = String(dateObj.getSeconds()).padStart(2, '0')
    
    return format
      .replace('YYYY', String(year))
      .replace('MM', month)
      .replace('DD', day)
      .replace('HH', hours)
      .replace('mm', minutes)
      .replace('ss', seconds)
  } catch (error) {
    // 如果格式化过程中出错，返回空字符串
    return ''
  }
}

/**
 * 格式化日期
 * @param date 日期字符串或Date对象
 * @returns 格式化后的日期字符串 YYYY-MM-DD
 */
export function formatDate(date: string | Date | undefined | null): string {
  return formatDateTime(date, 'YYYY-MM-DD')
}

/**
 * 格式化时间
 * @param date 日期字符串或Date对象
 * @returns 格式化后的时间字符串 HH:mm:ss
 */
export function formatTime(date: string | Date | undefined | null): string {
  return formatDateTime(date, 'HH:mm:ss')
}

/**
 * 人性化时间显示
 * @param date 日期字符串或Date对象
 * @returns 几秒前、几分钟前等人性化显示
 */
export function timeAgo(date: string | Date | undefined | null): string {
  // 处理空值或无效值
  if (!date || date === 'null' || date === 'undefined') return ''
  
  let dateObj: Date
  
  try {
    if (typeof date === 'string') {
      dateObj = new Date(date)
    } else if (date instanceof Date) {
      dateObj = date
    } else {
      // 如果是其他类型，尝试转换为字符串再处理
      dateObj = new Date(String(date))
    }
    
    // 检查日期是否有效
    if (isNaN(dateObj.getTime())) {
      return ''
    }
  } catch (error) {
    // 如果创建Date对象时出错，返回空字符串
    return ''
  }
  
  try {
    const now = new Date()
    const diffMs = now.getTime() - dateObj.getTime()
    const diffSecs = Math.floor(diffMs / 1000)
    const diffMins = Math.floor(diffSecs / 60)
    const diffHours = Math.floor(diffMins / 60)
    const diffDays = Math.floor(diffHours / 24)
    
    if (diffSecs < 60) {
      return `${diffSecs}秒前`
    } else if (diffMins < 60) {
      return `${diffMins}分钟前`
    } else if (diffHours < 24) {
      return `${diffHours}小时前`
    } else if (diffDays < 30) {
      return `${diffDays}天前`
    } else {
      return formatDateTime(dateObj)
    }
  } catch (error) {
    // 如果计算过程中出错，返回空字符串
    return ''
  }
}