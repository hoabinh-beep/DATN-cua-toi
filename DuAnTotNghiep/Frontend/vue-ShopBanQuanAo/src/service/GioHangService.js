const Api = 'http://localhost:8080/api/shop-ban-quan-ao/gio-hang'
const CheckoutApi = 'http://localhost:8080/api/shop-ban-quan-ao/thanh-toan-gio-hang'

const parseError = async (res, fallback) => {
  const text = await res.text()
  try {
    const json = JSON.parse(text)
    return json.message || fallback
  } catch {
    return text || fallback
  }
}

export const getGioHangByKhachHangService = async (idKhachHang) => {
  const res = await fetch(`${Api}/khach-hang/${idKhachHang}`)
  if (!res.ok) throw new Error(await parseError(res, 'Lỗi lấy giỏ hàng'))
  return await res.json()
}

export const addToCartService = async (data) => {
  const res = await fetch(`${Api}/add`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  if (!res.ok) throw new Error(await parseError(res, 'Lỗi thêm vào giỏ hàng'))
  return await res.json()
}

export const updateSoLuongGioHangChiTietService = async (idGioHangChiTiet, soLuong) => {
  const res = await fetch(`${Api}/chi-tiet/update/${idGioHangChiTiet}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ soLuong }),
  })
  if (!res.ok) throw new Error(await parseError(res, 'Lỗi cập nhật số lượng'))
  return await res.json()
}

export const deleteGioHangChiTietService = async (idGioHangChiTiet) => {
  const res = await fetch(`${Api}/chi-tiet/delete/${idGioHangChiTiet}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(await parseError(res, 'Lỗi xóa sản phẩm khỏi giỏ hàng'))
}

export const clearGioHangService = async (idKhachHang) => {
  const res = await fetch(`${Api}/clear/${idKhachHang}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(await parseError(res, 'Lỗi xóa toàn bộ giỏ hàng'))
}

export const apDungVoucherService = async (idKhachHang, maVoucher) => {
  const res = await fetch(`${CheckoutApi}/ap-dung-voucher`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ idKhachHang, maVoucher }),
  })
  if (!res.ok) throw new Error(await parseError(res, 'Voucher không hợp lệ'))
  return await res.json()
}

export const checkoutGioHangService = async (data) => {
  const res = await fetch(`${CheckoutApi}/checkout`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  if (!res.ok) throw new Error(await parseError(res, 'Thanh toán thất bại'))
  return await res.json()
}
