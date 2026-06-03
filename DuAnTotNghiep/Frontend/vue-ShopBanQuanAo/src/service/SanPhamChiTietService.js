const Api = 'http://localhost:8080/api/shop-ban-quan-ao/san-pham-chi-tiet'

export const getSanPhamBanHangService = async () => {
  const res = await fetch(`${Api}/ban-hang`)
  if (!res.ok) throw new Error((await res.text()) || 'Không tải được danh sách sản phẩm')
  return await res.json()
}
