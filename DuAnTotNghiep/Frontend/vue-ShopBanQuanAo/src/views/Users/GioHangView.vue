<template>
  <div class="cart-page">
    <section class="cart-hero">
      <div class="hero-content">
        <span class="eyebrow">Giỏ hàng của bạn</span>
        <h2>Kiểm tra đơn hàng trước khi thanh toán</h2>
        <p>Quản lý số lượng sản phẩm, áp mã giảm giá và tạo hóa đơn từ giỏ hàng theo khách hàng đang chọn.</p>
      </div>

      <div class="hero-actions">
        <router-link to="/san-pham" class="btn-soft">Tiếp tục mua sắm</router-link>
        <button class="btn-danger" :disabled="items.length === 0 || actionLoading" @click="openClearCartConfirm">
          Xóa giỏ hàng
        </button>
      </div>
    </section>

    <div class="quick-stats">
      <div class="stat-card">
        <span>Số sản phẩm</span>
        <strong>{{ items.length }}</strong>
      </div>
      <div class="stat-card">
        <span>Tổng số lượng</span>
        <strong>{{ tongSoLuong }}</strong>
      </div>
      <div class="stat-card highlight">
        <span>Tạm tính</span>
        <strong>{{ formatMoney(tongTien) }}</strong>
      </div>
      <div class="stat-card success">
        <span>Sau giảm</span>
        <strong>{{ formatMoney(finalTotal) }}</strong>
      </div>
    </div>

    <div v-if="loading" class="state-card loading-card">
      <div class="spinner"></div>
      <h3>Đang tải giỏ hàng</h3>
      <p>Vui lòng chờ trong giây lát...</p>
    </div>

    <div v-else-if="errorMessage" class="state-card error-card">
      <div class="state-icon">!</div>
      <h3>Có lỗi xảy ra</h3>
      <p>{{ errorMessage }}</p>
      <button class="btn-primary" @click="loadGioHang">Thử lại</button>
    </div>

    <div v-else-if="items.length === 0" class="state-card empty-card">
      <div class="state-icon">🛍</div>
      <h3>Giỏ hàng đang trống</h3>
      <p>Hãy chọn sản phẩm yêu thích để bắt đầu tạo đơn hàng.</p>
      <router-link to="/san-pham" class="btn-primary">Mua sắm ngay</router-link>
    </div>

    <div v-else class="cart-content">
      <section class="cart-list-panel">
        <div class="section-title">
          <div>
            <h3>Sản phẩm trong giỏ</h3>
            <p>{{ items.length }} dòng sản phẩm đang chờ thanh toán</p>
          </div>
        </div>

        <div class="cart-list">
          <article v-for="(item, index) in items" :key="item.id" class="cart-item">
            <div class="item-index">{{ index + 1 }}</div>

            <div class="product-box">
              <div class="product-image">{{ getFirstLetter(item) }}</div>
              <div class="product-info">
                <h4>{{ item.tenSanPhamChiTiet || item.tenSanPham || 'Sản phẩm' }}</h4>
                <div class="meta-line">
                  <span>Mã: <b>{{ item.maSanPhamChiTiet || '-' }}</b></span>
                  <span>Màu: <b>{{ item.mauSac || '-' }}</b></span>
                  <span>Size: <b>{{ item.kichThuoc || '-' }}</b></span>
                </div>
                <div class="stock-line">
                  <span class="stock-pill">Tồn kho: {{ item.soLuongTon ?? 0 }}</span>
                  <span :class="['badge', item.trangThaiSanPhamChiTiet ? 'active' : 'inactive']">
                    {{ item.trangThaiSanPhamChiTiet ? 'Đang bán' : 'Ngừng bán' }}
                  </span>
                </div>
              </div>
            </div>

            <div class="price-box">
              <span class="label">Đơn giá</span>
              <b>{{ formatMoney(item.giaBan) }}</b>
            </div>

            <div class="quantity-box">
              <span class="label">Số lượng</span>
              <div class="quantity-control">
                <button :disabled="item.soLuong <= 1 || actionLoading" @click="decreaseQuantity(item)">−</button>
                <input type="number" min="1" :max="item.soLuongTon || 999999" v-model.number="item.soLuong" @change="updateQuantity(item)" />
                <button :disabled="actionLoading || item.soLuong >= item.soLuongTon" @click="increaseQuantity(item)">+</button>
              </div>
            </div>

            <div class="total-box">
              <span class="label">Thành tiền</span>
              <b>{{ formatMoney(item.thanhTien) }}</b>
            </div>

            <button class="remove-btn" :disabled="actionLoading" @click="openRemoveItemConfirm(item)">
              Xóa
            </button>
          </article>
        </div>
      </section>

      <aside class="summary-card">
        <div class="summary-header">
          <span class="summary-icon">✓</span>
          <div>
            <h3>Thông tin thanh toán</h3>
            <p>Kiểm tra voucher và địa chỉ giao hàng</p>
          </div>
        </div>

        <div class="customer-card">
          <div>
            <span>Khách hàng</span>
            <b>{{ gioHang?.tenKhachHang || 'Khách hàng' }}</b>
          </div>
          <div>
            <span>Mã khách hàng</span>
            <b>{{ gioHang?.maKhachHang || '-' }}</b>
          </div>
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
          <div class="box-heading">
            <span>Mã giảm giá</span>
            <small>Áp dụng nếu đơn hàng đủ điều kiện</small>
          </div>
          <div class="voucher-input">
            <input v-model.trim="maVoucher" placeholder="VD: VC001" @keyup.enter="applyVoucher" />
            <button class="btn-apply" :disabled="actionLoading || !maVoucher" @click="applyVoucher">Áp dụng</button>
          </div>
          <p v-if="voucherResult" :class="voucherResult.hopLe ? 'voucher-success' : 'voucher-error'">
            {{ voucherResult.message }}
          </p>
          <button v-if="voucherResult" class="remove-voucher" @click="removeVoucher">Bỏ voucher đang áp dụng</button>
        </div>

        <div class="receiver-box">
          <div class="box-heading">
            <span>Thông tin nhận hàng</span>
            <small>Có thể bỏ trống để dùng thông tin mặc định</small>
          </div>

          <label>Người nhận</label>
          <input v-model.trim="checkoutForm.tenNguoiNhan" placeholder="Tên người nhận" />

          <label>Số điện thoại</label>
          <input v-model.trim="checkoutForm.soDienThoaiNguoiNhan" placeholder="Số điện thoại nhận hàng" />

          <label>Địa chỉ giao hàng</label>
          <textarea v-model.trim="checkoutForm.diaChiGiaoHang" rows="3" placeholder="Địa chỉ giao hàng"></textarea>

          <label>Ghi chú</label>
          <textarea v-model.trim="checkoutForm.ghiChu" rows="2" placeholder="Ghi chú cho đơn hàng"></textarea>
        </div>

        <div class="summary-total-box">
          <div class="summary-row discount">
            <span>Giảm giá</span>
            <b>-{{ formatMoney(discountAmount) }}</b>
          </div>
          <div class="summary-row total">
            <span>Phải thanh toán</span>
            <b>{{ formatMoney(finalTotal) }}</b>
          </div>
        </div>

        <button class="btn-primary full" :disabled="actionLoading || items.length === 0" @click="openCheckoutConfirm">
          {{ actionLoading ? 'Đang xử lý...' : 'Tạo hóa đơn' }}
        </button>
      </aside>
    </div>
  </div>

  <Teleport to="body">
    <div v-if="confirmModal.show" class="confirm-overlay" @click.self="closeConfirmModal">
      <div class="confirm-modal">
        <div :class="['confirm-icon', confirmModal.type]">
          <span>{{ confirmModal.icon }}</span>
        </div>

        <div class="confirm-content">
          <h3>{{ confirmModal.title }}</h3>
          <p>{{ confirmModal.message }}</p>
        </div>

        <div class="confirm-actions">
          <button class="confirm-cancel" :disabled="actionLoading" @click="closeConfirmModal">
            Hủy
          </button>

          <button :class="['confirm-submit', confirmModal.type]" :disabled="actionLoading" @click="handleConfirmAction">
            {{ actionLoading ? 'Đang xử lý...' : confirmModal.confirmText }}
          </button>
        </div>
      </div>
    </div>
  </Teleport>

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

const confirmModal = ref({
  show: false,
  title: '',
  message: '',
  confirmText: 'Xác nhận',
  icon: '!',
  type: 'danger',
  action: null,
  payload: null,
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

const openRemoveItemConfirm = (item) => {
  const productName = item.tenSanPhamChiTiet || item.tenSanPham || 'sản phẩm này'
  confirmModal.value = {
    show: true,
    title: 'Xóa sản phẩm khỏi giỏ?',
    message: `Bạn có chắc muốn xóa "${productName}" khỏi giỏ hàng không?`,
    confirmText: 'Xóa sản phẩm',
    icon: '×',
    type: 'danger',
    action: 'remove-item',
    payload: item,
  }
}

const openClearCartConfirm = () => {
  confirmModal.value = {
    show: true,
    title: 'Xóa toàn bộ giỏ hàng?',
    message: 'Tất cả sản phẩm trong giỏ hàng sẽ bị xóa khỏi danh sách chờ thanh toán.',
    confirmText: 'Xóa giỏ hàng',
    icon: '!',
    type: 'danger',
    action: 'clear-cart',
    payload: null,
  }
}

const openCheckoutConfirm = () => {
  confirmModal.value = {
    show: true,
    title: 'Tạo hóa đơn từ giỏ hàng?',
    message: 'Hệ thống sẽ tạo hóa đơn, áp dụng voucher hợp lệ và cập nhật tồn kho cho các sản phẩm trong giỏ.',
    confirmText: 'Tạo hóa đơn',
    icon: '✓',
    type: 'success',
    action: 'checkout',
    payload: null,
  }
}

const closeConfirmModal = () => {
  if (actionLoading.value) return

  confirmModal.value = {
    show: false,
    title: '',
    message: '',
    confirmText: 'Xác nhận',
    icon: '!',
    type: 'danger',
    action: null,
    payload: null,
  }
}

const handleConfirmAction = async () => {
  const action = confirmModal.value.action
  const payload = confirmModal.value.payload

  if (action === 'remove-item') {
    await removeItem(payload)
    closeConfirmModal()
    return
  }

  if (action === 'clear-cart') {
    await clearCart()
    closeConfirmModal()
    return
  }

  if (action === 'checkout') {
    await checkout()
    closeConfirmModal()
  }
}

const removeItem = async (item) => {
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
.cart-page {
  min-height: 100vh;
  padding: 28px;
  color: #0f172a;
  background:
    radial-gradient(circle at top left, rgba(79, 70, 229, 0.14), transparent 32rem),
    radial-gradient(circle at top right, rgba(245, 158, 11, 0.14), transparent 28rem),
    #f8fafc;
}

.cart-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 28px;
  margin-bottom: 18px;
  border: 1px solid rgba(255, 255, 255, 0.72);
  border-radius: 28px;
  background:
    linear-gradient(135deg, rgba(15, 23, 42, 0.94), rgba(30, 41, 59, 0.88)),
    linear-gradient(135deg, #4f46e5, #f59e0b);
  color: #ffffff;
  box-shadow: 0 22px 60px rgba(15, 23, 42, 0.16);
  overflow: hidden;
  position: relative;
}

.cart-hero::after {
  content: '';
  position: absolute;
  width: 260px;
  height: 260px;
  right: -70px;
  top: -90px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.11);
}

.hero-content,
.hero-actions {
  position: relative;
  z-index: 1;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 7px 12px;
  margin-bottom: 12px;
  border-radius: 999px;
  color: #fde68a;
  background: rgba(255, 255, 255, 0.1);
  font-size: 13px;
  font-weight: 800;
  letter-spacing: 0.02em;
}

.cart-hero h2 {
  max-width: 680px;
  margin: 0;
  font-size: clamp(28px, 3vw, 42px);
  line-height: 1.08;
  font-weight: 900;
  letter-spacing: -0.04em;
}

.cart-hero p {
  max-width: 680px;
  margin: 12px 0 0;
  color: #cbd5e1;
  line-height: 1.7;
}

.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.quick-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 22px;
}

.stat-card {
  padding: 18px;
  border: 1px solid #e2e8f0;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.07);
  backdrop-filter: blur(12px);
}

.stat-card span {
  display: block;
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
}

.stat-card strong {
  display: block;
  margin-top: 8px;
  color: #0f172a;
  font-size: 22px;
  font-weight: 900;
}

.stat-card.highlight strong { color: #4f46e5; }
.stat-card.success strong { color: #15803d; }

.cart-content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 410px;
  gap: 24px;
  align-items: flex-start;
}

.cart-list-panel,
.summary-card,
.state-card {
  border: 1px solid #e2e8f0;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 28px;
  box-shadow: 0 18px 50px rgba(15, 23, 42, 0.08);
}

.cart-list-panel {
  padding: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.section-title h3,
.summary-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 900;
}

.section-title p,
.summary-header p {
  margin: 4px 0 0;
  color: #64748b;
  font-size: 13px;
}

.cart-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.cart-item {
  display: grid;
  grid-template-columns: 42px minmax(280px, 1.65fr) 130px 160px 150px 70px;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 1px solid #e2e8f0;
  border-radius: 22px;
  background: #ffffff;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.cart-item:hover {
  transform: translateY(-2px);
  border-color: #c7d2fe;
  box-shadow: 0 18px 34px rgba(79, 70, 229, 0.1);
}

.item-index {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  color: #4f46e5;
  background: #eef2ff;
  font-weight: 900;
}

.product-box {
  display: flex;
  align-items: center;
  gap: 14px;
}

.product-image {
  width: 76px;
  height: 76px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  border-radius: 22px;
  color: #ffffff;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.18), transparent),
    linear-gradient(135deg, #4f46e5, #f59e0b);
  font-size: 28px;
  font-weight: 900;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.2);
}

.product-info h4 {
  margin: 0 0 9px;
  color: #0f172a;
  font-size: 16px;
  font-weight: 900;
}

.meta-line,
.stock-line {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.meta-line span {
  color: #64748b;
  font-size: 13px;
}

.meta-line b {
  color: #334155;
}

.stock-line {
  margin-top: 9px;
}

.stock-pill {
  padding: 5px 9px;
  border-radius: 999px;
  background: #f1f5f9;
  color: #475569;
  font-size: 12px;
  font-weight: 800;
}

.label {
  display: block;
  margin-bottom: 8px;
  color: #64748b;
  font-size: 12px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.price-box b,
.total-box b {
  color: #0f172a;
  font-size: 15px;
  font-weight: 900;
}

.total-box b { color: #4f46e5; }

.quantity-control {
  display: inline-flex;
  align-items: center;
  padding: 4px;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  background: #f8fafc;
}

.quantity-control button {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 10px;
  background: #ffffff;
  color: #0f172a;
  cursor: pointer;
  font-size: 18px;
  font-weight: 900;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.08);
}

.quantity-control input {
  width: 58px;
  height: 32px;
  border: none;
  background: transparent;
  text-align: center;
  outline: none;
  font-weight: 900;
  color: #0f172a;
}

.remove-btn {
  border: none;
  border-radius: 14px;
  padding: 10px 12px;
  background: #fff1f2;
  color: #e11d48;
  cursor: pointer;
  font-weight: 900;
}

.remove-btn:hover {
  background: #ffe4e6;
}

.summary-card {
  position: sticky;
  top: 24px;
  padding: 22px;
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e2e8f0;
}

.summary-icon {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  background: #dcfce7;
  color: #15803d;
  font-weight: 900;
}

.customer-card {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin: 16px 0;
}

.customer-card div {
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  background: #f8fafc;
}

.customer-card span,
.customer-card b {
  display: block;
}

.customer-card span {
  color: #64748b;
  font-size: 12px;
  font-weight: 800;
}

.customer-card b {
  margin-top: 5px;
  color: #0f172a;
  font-size: 13px;
}

.summary-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  color: #334155;
}

.summary-row b {
  text-align: right;
  color: #0f172a;
  font-weight: 900;
}

.voucher-box,
.receiver-box {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #cbd5e1;
}

.box-heading {
  margin-bottom: 10px;
}

.box-heading span {
  display: block;
  color: #0f172a;
  font-weight: 900;
}

.box-heading small {
  color: #64748b;
}

.voucher-input {
  display: flex;
  gap: 8px;
}

.voucher-input input,
.receiver-box input,
.receiver-box textarea {
  width: 100%;
  border: 1px solid #dbe3ef;
  border-radius: 14px;
  padding: 12px 13px;
  outline: none;
  color: #0f172a;
  background: #ffffff;
  transition: border-color 0.16s ease, box-shadow 0.16s ease;
}

.voucher-input input:focus,
.receiver-box input:focus,
.receiver-box textarea:focus {
  border-color: #818cf8;
  box-shadow: 0 0 0 4px rgba(129, 140, 248, 0.16);
}

.receiver-box {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.receiver-box label {
  color: #334155;
  font-size: 13px;
  font-weight: 800;
}

.btn-apply {
  border: none;
  border-radius: 14px;
  padding: 0 14px;
  background: #0f172a;
  color: #ffffff;
  cursor: pointer;
  font-weight: 900;
  white-space: nowrap;
}

.voucher-success,
.voucher-error {
  margin: 9px 0 0;
  padding: 9px 11px;
  border-radius: 14px;
  font-size: 13px;
  font-weight: 800;
}

.voucher-success {
  color: #166534;
  background: #dcfce7;
}

.voucher-error {
  color: #991b1b;
  background: #fee2e2;
}

.remove-voucher {
  margin-top: 8px;
  border: none;
  background: transparent;
  color: #e11d48;
  cursor: pointer;
  padding: 0;
  font-size: 13px;
  font-weight: 800;
}

.summary-total-box {
  margin-top: 16px;
  padding: 16px;
  border-radius: 20px;
  background: linear-gradient(180deg, #f8fafc, #eef2ff);
}

.summary-row.discount b {
  color: #e11d48;
}

.summary-row.total {
  margin-bottom: 0;
  padding-top: 12px;
  border-top: 1px solid #dbe3ef;
  font-size: 18px;
}

.summary-row.total b {
  color: #4f46e5;
  font-size: 21px;
}

.state-card {
  min-height: 340px;
  display: grid;
  place-items: center;
  text-align: center;
  padding: 46px;
}

.state-card h3 {
  margin: 12px 0 8px;
  font-size: 24px;
  font-weight: 900;
}

.state-card p {
  max-width: 520px;
  margin: 0 auto 18px;
  color: #64748b;
}

.state-icon {
  width: 72px;
  height: 72px;
  display: grid;
  place-items: center;
  border-radius: 24px;
  background: #eef2ff;
  color: #4f46e5;
  font-size: 34px;
  font-weight: 900;
}

.error-card .state-icon {
  background: #fee2e2;
  color: #dc2626;
}

.spinner {
  width: 48px;
  height: 48px;
  border: 5px solid #e0e7ff;
  border-top-color: #4f46e5;
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

.btn-primary,
.btn-soft,
.btn-danger {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 15px;
  padding: 12px 18px;
  cursor: pointer;
  font-weight: 900;
  text-decoration: none;
  transition: transform 0.16s ease, box-shadow 0.16s ease, background 0.16s ease;
}

.btn-primary {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  color: #ffffff;
  box-shadow: 0 12px 26px rgba(79, 70, 229, 0.28);
}

.btn-soft {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.14);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.16);
}

.btn-danger {
  color: #ffffff;
  background: linear-gradient(135deg, #e11d48, #dc2626);
}

.btn-primary:hover,
.btn-soft:hover,
.btn-danger:hover {
  transform: translateY(-1px);
}

.full {
  width: 100%;
  margin-top: 16px;
}

.badge {
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 900;
}

.badge.active {
  background: #dcfce7;
  color: #166534;
}

.badge.inactive {
  background: #fee2e2;
  color: #991b1b;
}

button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  transform: none !important;
}


.confirm-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: rgba(15, 23, 42, 0.58);
  backdrop-filter: blur(8px);
  animation: confirmFadeIn 0.18s ease;
}

.confirm-modal {
  width: 100%;
  max-width: 460px;
  padding: 30px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.28);
  animation: confirmPop 0.22s ease;
}

.confirm-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 18px;
  border-radius: 22px;
  color: #ffffff;
  font-size: 34px;
  font-weight: 900;
}

.confirm-icon.danger {
  background: linear-gradient(135deg, #fb7185, #ef4444);
  box-shadow: 0 14px 30px rgba(239, 68, 68, 0.32);
}

.confirm-icon.success {
  background: linear-gradient(135deg, #34d399, #16a34a);
  box-shadow: 0 14px 30px rgba(22, 163, 74, 0.26);
}

.confirm-content h3 {
  margin: 0 0 10px;
  color: #0f172a;
  font-size: 24px;
  font-weight: 950;
}

.confirm-content p {
  margin: 0;
  color: #64748b;
  font-size: 15px;
  line-height: 1.65;
}

.confirm-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 26px;
}

.confirm-cancel,
.confirm-submit {
  border: none;
  border-radius: 14px;
  padding: 12px 18px;
  cursor: pointer;
  font-weight: 900;
  transition: transform 0.18s ease, box-shadow 0.18s ease, background 0.18s ease;
}

.confirm-cancel {
  color: #334155;
  background: #f1f5f9;
}

.confirm-cancel:hover {
  background: #e2e8f0;
}

.confirm-submit.danger {
  color: #ffffff;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  box-shadow: 0 12px 26px rgba(220, 38, 38, 0.28);
}

.confirm-submit.success {
  color: #ffffff;
  background: linear-gradient(135deg, #22c55e, #16a34a);
  box-shadow: 0 12px 26px rgba(22, 163, 74, 0.24);
}

.confirm-submit:hover {
  transform: translateY(-1px);
}

@keyframes confirmFadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes confirmPop {
  from {
    opacity: 0;
    transform: translateY(14px) scale(0.96);
  }

  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@media (max-width: 1260px) {
  .cart-content {
    grid-template-columns: 1fr;
  }

  .summary-card {
    position: static;
  }

  .cart-item {
    grid-template-columns: 38px minmax(260px, 1fr) 130px 160px 150px 70px;
  }
}

@media (max-width: 900px) {
  .cart-page {
    padding: 16px;
  }

  .cart-hero,
  .section-title {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-actions {
    justify-content: flex-start;
  }

  .quick-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .cart-item {
    grid-template-columns: 1fr;
  }

  .item-index {
    display: none;
  }

  .customer-card {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .quick-stats {
    grid-template-columns: 1fr;
  }

  .voucher-input {
    flex-direction: column;
  }
}
</style>
