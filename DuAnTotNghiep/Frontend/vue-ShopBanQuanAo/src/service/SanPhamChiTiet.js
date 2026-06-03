const API_BAN_HANG = 'http://localhost:8080/api/shop-ban-quan-ao/san-pham-chi-tiet/ban-hang'
const API_BY_ID = 'http://localhost:8080/spct'

export const getAllSanPhamChiTiet = async () => {
  const res = await fetch(API_BAN_HANG)
  if (!res.ok) throw new Error('Lỗi lấy sản phẩm')
  return await res.json()
}

export const getSanPhamChiTietById = async (id) => {
  const res = await fetch(`${API_BY_ID}/${id}`)
  if (!res.ok) throw new Error('Lỗi lấy chi tiết sản phẩm')
  return await res.json()
}
