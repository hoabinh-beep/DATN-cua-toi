<<<<<<< HEAD
const API = 'http://localhost:8080/spct'
=======
const API_BAN_HANG = 'http://localhost:8080/api/shop-ban-quan-ao/san-pham-chi-tiet/ban-hang'
const API_BY_ID = 'http://localhost:8080/spct'
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989

// ================= GET ALL =================
export const getAllSanPhamChiTiet = async () => {
<<<<<<< HEAD
  const res = await fetch(API)

  if (!res.ok) {
    throw new Error('Lỗi lấy danh sách SPCT')
  }

  return await res.json()
}

// ================= GET BY ID =================
export const getSanPhamChiTietById = async (id) => {
  const res = await fetch(`${API}/detail/${id}`)

  if (!res.ok) {
    throw new Error('Lỗi lấy chi tiết SPCT')
  }

=======
  const res = await fetch(API_BAN_HANG)
  if (!res.ok) throw new Error('Lỗi lấy sản phẩm')
  return await res.json()
}

export const getSanPhamChiTietById = async (id) => {
  const res = await fetch(`${API_BY_ID}/${id}`)
  if (!res.ok) throw new Error('Lỗi lấy chi tiết sản phẩm')
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989
  return await res.json()
}

// ================= CREATE =================
export const createSanPhamChiTiet = async (data) => {
  const res = await fetch(API, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(data),
  })

  if (!res.ok) {
    throw new Error('Lỗi thêm SPCT')
  }

  return await res.json()
}

// ================= UPDATE =================
export const updateSanPhamChiTiet = async (id, data) => {
  const res = await fetch(`${API}/update/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(data),
  })

  if (!res.ok) {
    throw new Error('Lỗi cập nhật SPCT')
  }

  return await res.json()
}

// ================= DELETE =================
export const deleteSanPhamChiTiet = async (id) => {
  const res = await fetch(`${API}/delete/${id}`, {
    method: 'DELETE',
  })

  if (!res.ok) {
    throw new Error('Lỗi xóa SPCT')
  }

  return await res.text()
}
