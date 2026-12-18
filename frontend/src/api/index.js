import request from './request'

// 认证
export const authApi = {
  login(data) {
    return request.post('/api/auth/login', data)
  },
  // 家长注册（注册成功即返回 token）
  register(data) {
    return request.post('/api/auth/register', data)
  },
  me() {
    return request.get('/api/auth/me')
  }
}

// 老师
export const teacherApi = {
  list() {
    return request.get('/api/teachers')
  },
  create(data) {
    return request.post('/api/teachers', data)
  },
  update(id, data) {
    return request.put(`/api/teachers/${id}`, data)
  },
  remove(id) {
    return request.delete(`/api/teachers/${id}`)
  }
}

// 学生
export const studentApi = {
  page(params) {
    return request.get('/api/students', { params })
  },
  all() {
    return request.get('/api/students/all')
  },
  create(data) {
    return request.post('/api/students', data)
  },
  update(id, data) {
    return request.put(`/api/students/${id}`, data)
  },
  remove(id) {
    return request.delete(`/api/students/${id}`)
  }
}

// 排课
export const slotApi = {
  list() {
    return request.get('/api/slots')
  },
  create(data) {
    return request.post('/api/slots', data)
  },
  remove(id) {
    return request.delete(`/api/slots/${id}`)
  }
}

// 课时记录
export const recordApi = {
  list(params) {
    return request.get('/api/records', { params })
  },
  create(data) {
    return request.post('/api/records', data)
  },
  update(id, data) {
    return request.put(`/api/records/${id}`, data)
  },
  remove(id) {
    return request.delete(`/api/records/${id}`)
  }
}

// 收入流水
export const feeApi = {
  list(params) {
    return request.get('/api/fees', { params })
  },
  create(data) {
    return request.post('/api/fees', data)
  },
  remove(id) {
    return request.delete(`/api/fees/${id}`)
  }
}

// 老师结算
export const settlementApi = {
  list(params) {
    return request.get('/api/settlements', { params })
  },
  generate(data) {
    return request.post('/api/settlements/generate', data)
  },
  settle(id) {
    return request.put(`/api/settlements/${id}/settle`)
  }
}

// 工作台
export const dashboardApi = {
  stats() {
    return request.get('/api/dashboard')
  }
}

// 家长管理（管理员）
export const parentApi = {
  page(params) {
    return request.get('/api/parents', { params })
  },
  remove(id) {
    return request.delete(`/api/parents/${id}`)
  }
}

// 站点宣传设置（管理员）
export const settingApi = {
  get() {
    return request.get('/api/settings')
  },
  update(data) {
    return request.put('/api/settings', data)
  },
  upload(file) {
    const fd = new FormData()
    fd.append('file', file)
    return request.post('/api/settings/upload', fd, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

// 家长端公开接口（免登录）
export const publicApi = {
  site() {
    return request.get('/api/public/site')
  },
  teachers() {
    return request.get('/api/public/teachers')
  },
  schedule() {
    return request.get('/api/public/schedule')
  }
}
