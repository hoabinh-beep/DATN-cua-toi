<template>
  <div class="cart-page">
    <div class="page-header">
      <div>
        <h2>Giỏ hàng</h2>
        <p>Kiểm tra sản phẩm, áp voucher và tạo hóa đơn mua hàng.</p>
      </div>

      <div class="header-actions">
        <router-link to="/san-pham" class="btn-light">Tiếp tục mua sắm</router-link>
        <button class="btn-danger" :disabled="items.length === 0 || actionLoading" @click="clearCart">
          Xóa toàn bộ
        </button>
      </div>
    </div>

    <div v-if="loading" class="state-card">Đang tải giỏ hàng...</div>

    <div v-else-if="errorMessage" class="state-card error">
      <h3>Có lỗi xảy ra</h3>
      <p>{{ errorMessage }}</p>
      <button class="btn-primary" @click="loadGioHang">Thử lại</button>
    </div>

    <div v-else-if="items.length === 0" class="state-card empty">
      <h3>Giỏ hàng đang trống</h3>
      <p>Bạn chưa có sản phẩm nào trong giỏ hàng.</p>
      <router-link to="/san-pham" class="btn-primary">Mua sắm ngay</router-link>
    </div>

    <div v-else class="cart-content">
      <div class="cart-list">
        <div v-for="item in items" :key="item.id" class="cart-item">
          <div class="product-box">
            <div class="product-image">{{ getFirstLetter(item) }}</div>
            <div>
              <h4>{{ item.tenSanPhamChiTiet || item.tenSanPham || 'Sản phẩm' }}</h4>
              <p>Mã: <b>{{ item.maSanPhamChiTiet || '-' }}</b></p>
              <p>Màu: <b>{{ item.mauSac || '-' }}</b> | Size: <b>{{ item.kichThuoc || '-' }}</b></p>
              <p>Tồn kho: <b>{{ item.soLuongTon ?? 0 }}</b></p>
              <p>
                Trạng thái:
                <span :class="['badge', item.trangThaiSanPhamChiTiet ? 'active' : 'inactive']">
                  {{ item.trangThaiSanPhamChiTiet ? 'Đang bán' : 'Ngừng bán' }}
                </span>
              </p>
            </div>
          </div>

          <div class="price-box">
            <span class="label">Đơn giá</span>
            <b>{{ formatMoney(item.giaBan) }}</b>
          </div>

          <div class="quantity-box">
            <span class="label">Số lượng</span>
            <div class="quantity-control">
              <button :disabled="item.soLuong <= 1 || actionLoading" @click="decreaseQuantity(item)">-</button>
              <input type="number" min="1" :max="item.soLuongTon || 999999" v-model.number="item.soLuong" @change="updateQuantity(item)" />
              <button :disabled="actionLoading || item.soLuong >= item.soLuongTon" @click="increaseQuantity(item)">+</button>
            </div>
          </div>

          <div class="total-box">
            <span class="label">Thành tiền</span>
            <b>{{ formatMoney(item.thanhTien) }}</b>
          </div>

          <button class="remove-btn" :disabled="actionLoading" @click="removeItem(item)">Xóa</button>
        </div>
      </div>

      <div class="summary-card">
        <h3>Thanh toán</h3>

        <div class="summary-row">
          <span>Khách hàng</span>
          <b>{{ gioHang?.tenKhachHang || 'Khách hàng' }}</b>
        </div>
        <div class="summary-row">
          <span>Mã khách hàng</span>
          <b>{{ gioHang?.maKhachHang || '-' }}</b>
        </div>
        <div class="summary-row">
          <span>Tổng số lượng</span>
          <b>{{ tongSoLuong }}</b>
        </div>
        <div class="summary-row">
          <span>Tổng tiền hàng</span>
          <b>{{ formatMoney(tongTien) }}</b>
        </div>

        <div class="voucher-box">
          <label>Mã voucher</label>
          <div class="voucher-input">
            <input v-model.trim="maVoucher" placeholder="Nhập mã voucher" @keyup.enter="applyVoucher" />
            <button class="btn-light" :disabled="actionLoading || !maVoucher" @click="applyVoucher">Áp dụng</button>
          </div>
          <p v-if="voucherResult" :class="voucherResult.hopLe ? 'voucher-success' : 'voucher-error'">
            {{ voucherResult.message }}
          </p>
          <button v-if="voucherResult" class="remove-voucher" @click="removeVoucher">Bỏ voucher</button>
        </div>

        <div class="receiver-box">
          <label>Người nhận</label>
          <input v-model.trim="checkoutForm.tenNguoiNhan" placeholder="Bỏ trống để lấy tên khách hàng" />
          <label>Số điện thoại</label>
          <input v-model.trim="checkoutForm.soDienThoaiNguoiNhan" placeholder="Bỏ trống để lấy số tài khoản" />
          <label>Địa chỉ giao hàng</label>
          <textarea v-model.trim="checkoutForm.diaChiGiaoHang" rows="3" placeholder="Bỏ trống để lấy địa chỉ mặc định"></textarea>
          <label>Ghi chú</label>
          <textarea v-model.trim="checkoutForm.ghiChu" rows="2" placeholder="Ghi chú đơn hàng"></textarea>
        </div>

        <div class="summary-row discount">
          <span>Giảm giá</span>
          <b>-{{ formatMoney(discountAmount) }}</b>
        </div>
        <div class="summary-row total">
          <span>Phải thanh toán</span>
          <b>{{ formatMoney(finalTotal) }}</b>
        </div>

        <button class="btn-primary full" :disabled="actionLoading || items.length === 0" @click="checkout">
          Tạo hóa đơn
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useToast } from 'vue-toastification'
import {
  apDungVoucherService,
  checkoutGioHangService,
  clearGioHangService,
  deleteGioHangChiTietService,
  getGioHangByKhachHangService,
  updateSoLuongGioHangChiTietService,
} from '@/service/GioHangService'

const toast = useToast()
const ID_KHACH_HANG_TEST = Number(localStorage.getItem('idKhachHang')) || 1

const gioHang = ref(null)
const loading = ref(false)
const actionLoading = ref(false)
const errorMessage = ref('')
const maVoucher = ref('')
const voucherResult = ref(null)
const checkoutForm = ref({
  tenNguoiNhan: '',
  soDienThoaiNguoiNhan: '',
  diaChiGiaoHang: '',
  ghiChu: '',
})

const items = computed(() => Array.isArray(gioHang.value?.chiTietList) ? gioHang.value.chiTietList : [])
const tongSoLuong = computed(() => gioHang.value?.tongSoLuong ?? items.value.reduce((sum, item) => sum + Number(item.soLuong || 0), 0))
const tongTien = computed(() => gioHang.value?.tongTien ?? items.value.reduce((sum, item) => sum + Number(item.thanhTien || 0), 0))
const discountAmount = computed(() => voucherResult.value?.hopLe ? Number(voucherResult.value.soTienGiam || 0) : 0)
const finalTotal = computed(() => Math.max(Number(tongTien.value || 0) - discountAmount.value, 0))

const loadGioHang = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    gioHang.value = await getGioHangByKhachHangService(ID_KHACH_HANG_TEST)
    voucherResult.value = null
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}

const formatMoney = (value) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(Number(value || 0))
const getFirstLetter = (item) => (item.tenSanPhamChiTiet || item.tenSanPham || 'SP').trim().charAt(0).toUpperCase()

const updateQuantity = async (item) => {
  if (!item.soLuong || item.soLuong <= 0) item.soLuong = 1
  if (item.soLuongTon !== null && item.soLuongTon !== undefined && item.soLuong > item.soLuongTon) {
    toast.error(`Số lượng tồn chỉ còn ${item.soLuongTon}`)
    item.soLuong = item.soLuongTon
    return
  }
  actionLoading.value = true
  try {
    gioHang.value = await updateSoLuongGioHangChiTietService(item.id, item.soLuong)
    voucherResult.value = null
    toast.success('Cập nhật số lượng thành công')
  } catch (error) {
    toast.error(error.message)
    await loadGioHang()
  } finally {
    actionLoading.value = false
  }
}

const increaseQuantity = async (item) => {
  item.soLuong = Number(item.soLuong || 0) + 1
  await updateQuantity(item)
}

const decreaseQuantity = async (item) => {
  if (item.soLuong <= 1) return
  item.soLuong = Number(item.soLuong || 0) - 1
  await updateQuantity(item)
}

const removeItem = async (item) => {
  const productName = item.tenSanPhamChiTiet || item.tenSanPham || 'sản phẩm này'
  if (!confirm(`Bạn có chắc muốn xóa "${productName}" khỏi giỏ hàng?`)) return
  actionLoading.value = true
  try {
    await deleteGioHangChiTietService(item.id)
    toast.success('Đã xóa sản phẩm khỏi giỏ hàng')
    await loadGioHang()
  } catch (error) {
    toast.error(error.message)
  } finally {
    actionLoading.value = false
  }
}

const clearCart = async () => {
  if (!confirm('Bạn có chắc muốn xóa toàn bộ giỏ hàng?')) return
  actionLoading.value = true
  try {
    await clearGioHangService(ID_KHACH_HANG_TEST)
    toast.success('Đã xóa toàn bộ giỏ hàng')
    await loadGioHang()
  } catch (error) {
    toast.error(error.message)
  } finally {
    actionLoading.value = false
  }
}

const applyVoucher = async () => {
  if (!maVoucher.value) return
  actionLoading.value = true
  try {
    voucherResult.value = await apDungVoucherService(ID_KHACH_HANG_TEST, maVoucher.value)
    if (voucherResult.value.hopLe) toast.success(voucherResult.value.message)
    else toast.error(voucherResult.value.message)
  } catch (error) {
    voucherResult.value = null
    toast.error(error.message)
  } finally {
    actionLoading.value = false
  }
}

const removeVoucher = () => {
  maVoucher.value = ''
  voucherResult.value = null
}

const checkout = async () => {
  if (!confirm('Xác nhận tạo hóa đơn từ giỏ hàng này?')) return
  actionLoading.value = true
  try {
    const result = await checkoutGioHangService({
      idKhachHang: ID_KHACH_HANG_TEST,
      maVoucher: voucherResult.value?.hopLe ? maVoucher.value : '',
      phiVanChuyen: 0,
      loaiHoaDon: 'online',
      ...checkoutForm.value,
    })
    toast.success(`Tạo hóa đơn ${result.hoaDon?.maHoaDon || ''} thành công`)
    maVoucher.value = ''
    voucherResult.value = null
    await loadGioHang()
  } catch (error) {
    toast.error(error.message)
  } finally {
    actionLoading.value = false
  }
}

onMounted(loadGioHang)
</script>

<style scoped>
.cart-page { padding: 28px; min-height: 100vh; background: #f8fafc; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { margin: 0; font-size: 28px; font-weight: 800; color: #0f172a; }
.page-header p { margin: 6px 0 0; color: #64748b; }
.header-actions { display: flex; gap: 10px; }
.cart-content { display: grid; grid-template-columns: 1fr 380px; gap: 24px; align-items: flex-start; }
.cart-list { display: flex; flex-direction: column; gap: 16px; }
.cart-item { background: #fff; border: 1px solid #e2e8f0; border-radius: 18px; padding: 18px; display: grid; grid-template-columns: 1.7fr 130px 160px 150px 70px; gap: 16px; align-items: center; box-shadow: 0 1px 3px rgba(15, 23, 42, .06); }
.product-box { display: flex; gap: 14px; align-items: center; }
.product-image { width: 72px; height: 72px; border-radius: 16px; background: linear-gradient(135deg, #3b82f6, #8b5cf6); color: #fff; display: flex; align-items: center; justify-content: center; font-size: 28px; font-weight: 800; flex-shrink: 0; }
.product-box h4 { margin: 0 0 8px; font-size: 16px; color: #0f172a; font-weight: 800; }
.product-box p { margin: 3px 0; color: #64748b; font-size: 13px; }
.label { display: block; color: #64748b; font-size: 12px; margin-bottom: 8px; }
.quantity-control { display: flex; align-items: center; }
.quantity-control button { width: 34px; height: 34px; border: 1px solid #cbd5e1; background: #f8fafc; color: #0f172a; cursor: pointer; border-radius: 8px; }
.quantity-control input { width: 62px; height: 34px; border: 1px solid #cbd5e1; text-align: center; margin: 0 6px; border-radius: 8px; }
.remove-btn { border: none; background: #fee2e2; color: #dc2626; padding: 9px 12px; border-radius: 10px; cursor: pointer; font-weight: 700; }
.summary-card { background: #fff; border: 1px solid #e2e8f0; border-radius: 18px; padding: 22px; box-shadow: 0 1px 3px rgba(15, 23, 42, .06); }
.summary-card h3 { margin: 0 0 18px; color: #0f172a; font-weight: 800; }
.summary-row { display: flex; justify-content: space-between; gap: 12px; margin-bottom: 14px; color: #334155; }
.summary-row b { text-align: right; color: #0f172a; }
.summary-row.discount b { color: #dc2626; }
.summary-row.total { border-top: 1px solid #e2e8f0; padding-top: 16px; font-size: 18px; }
.voucher-box, .receiver-box { border-top: 1px solid #e2e8f0; padding-top: 14px; margin-top: 14px; display: flex; flex-direction: column; gap: 8px; }
.voucher-box label, .receiver-box label { font-weight: 700; color: #334155; font-size: 13px; }
.voucher-input { display: flex; gap: 8px; }
.voucher-input input, .receiver-box input, .receiver-box textarea { width: 100%; border: 1px solid #cbd5e1; border-radius: 10px; padding: 10px 12px; outline: none; }
.voucher-success { color: #15803d; margin: 0; font-size: 13px; }
.voucher-error { color: #dc2626; margin: 0; font-size: 13px; }
.remove-voucher { width: fit-content; border: none; background: transparent; color: #dc2626; cursor: pointer; padding: 0; font-size: 13px; }
.state-card { background: #fff; border: 1px solid #e2e8f0; border-radius: 18px; padding: 40px; text-align: center; color: #334155; box-shadow: 0 1px 3px rgba(15, 23, 42, .06); }
.state-card.error { border-color: #fecaca; color: #dc2626; }
.btn-primary, .btn-light, .btn-danger { border: none; padding: 10px 16px; border-radius: 10px; cursor: pointer; font-weight: 700; text-decoration: none; display: inline-block; }
.btn-primary { background: #3b82f6; color: #fff; }
.btn-light { background: #e2e8f0; color: #0f172a; }
.btn-danger { background: #dc2626; color: #fff; }
.full { width: 100%; margin-top: 10px; }
.badge { padding: 4px 8px; border-radius: 999px; font-size: 12px; font-weight: 700; }
.badge.active { background: #dcfce7; color: #15803d; }
.badge.inactive { background: #fee2e2; color: #dc2626; }
button:disabled { opacity: .55; cursor: not-allowed; }
@media (max-width: 1100px) { .cart-content { grid-template-columns: 1fr; } .cart-item { grid-template-columns: 1fr; } .page-header { flex-direction: column; align-items: flex-start; gap: 16px; } }
</style>
