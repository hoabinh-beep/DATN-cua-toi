<template>
  <div class="voucher-page">
    <section class="voucher-hero">
      <div>
        <span class="eyebrow">Quản lý khuyến mãi</span>
        <h2>Phiếu giảm giá</h2>
        <p>Tạo, theo dõi và kiểm soát điều kiện áp dụng voucher cho đơn hàng.</p>
      </div>
      <button class="btn-primary hero-button" @click="openCreateForm">+ Thêm phiếu giảm giá</button>
    </section>

    <div class="stat-grid">
      <div class="stat-card">
        <span>Tổng phiếu</span>
        <strong>{{ vouchers.length }}</strong>
        <small>Đang hiển thị trên trang</small>
      </div>
      <div class="stat-card success">
        <span>Đang hoạt động</span>
        <strong>{{ activeCount }}</strong>
        <small>Có thể áp dụng</small>
      </div>
      <div class="stat-card warning">
        <span>Đã dùng</span>
        <strong>{{ usedQuantity }}</strong>
        <small>Lượt sử dụng</small>
      </div>
      <div class="stat-card purple">
        <span>Còn lại</span>
        <strong>{{ remainingQuantity }}</strong>
        <small>Lượt khả dụng</small>
      </div>
    </div>

    <div class="toolbar-card">
      <div class="search-box">
        <span class="search-icon">⌕</span>
        <input v-model="keyword" @keyup.enter="fetchVouchers" placeholder="Tìm mã, tên hoặc loại giảm giá..." />
      </div>
      <div class="toolbar-actions">
        <button class="btn-primary" @click="fetchVouchers">Tìm kiếm</button>
        <button class="btn-light" @click="resetSearch">Làm mới</button>
      </div>
    </div>

    <transition name="slide-fade">
      <div v-if="showForm" class="form-card">
        <div class="form-title">
          <div>
            <span class="form-badge">{{ form.id ? 'Cập nhật' : 'Thêm mới' }}</span>
            <h3>{{ form.id ? 'Cập nhật phiếu giảm giá' : 'Tạo phiếu giảm giá mới' }}</h3>
            <p>Nhập đầy đủ thông tin để hệ thống kiểm tra điều kiện sử dụng voucher.</p>
          </div>
          <button class="btn-light" @click="closeForm">Đóng</button>
        </div>

        <div class="form-grid">
          <label>
            <span>Mã voucher *</span>
            <input v-model.trim="form.maVoucher" maxlength="30" placeholder="VD: VC001" />
          </label>

          <label>
            <span>Tên voucher *</span>
            <input v-model.trim="form.tenVoucher" maxlength="200" placeholder="VD: Giảm 10% đơn hàng" />
          </label>

          <label>
            <span>Loại giảm giá *</span>
            <select v-model="form.loaiGiamGia">
              <option value="phan_tram">Phần trăm</option>
              <option value="tien_mat">Tiền mặt</option>
            </select>
          </label>

          <label>
            <span>Giá trị giảm *</span>
            <input type="number" min="1" step="1000" v-model.number="form.giaTriGiam" />
          </label>

          <label>
            <span>Đơn hàng tối thiểu</span>
            <input type="number" min="0" step="1000" v-model.number="form.giaTriDonHangToiThieu" />
          </label>

          <label>
            <span>Giảm tối đa</span>
            <input type="number" min="0" step="1000" v-model.number="form.giaTriGiamToiDa" />
          </label>

          <label>
            <span>Số lượng</span>
            <input type="number" min="0" v-model.number="form.soLuong" />
          </label>

          <label>
            <span>Đã dùng</span>
            <input type="number" min="0" v-model.number="form.soLuongDaDung" />
          </label>

          <label>
            <span>Trạng thái</span>
            <select v-model.number="form.trangThai">
              <option :value="1">Hoạt động</option>
              <option :value="0">Ngừng hoạt động</option>
            </select>
          </label>

          <label>
            <span>Ngày bắt đầu *</span>
            <input type="datetime-local" v-model="form.ngayBatDau" />
          </label>

          <label>
            <span>Ngày kết thúc *</span>
            <input type="datetime-local" v-model="form.ngayKetThuc" />
          </label>

          <label class="full">
            <span>Mô tả</span>
            <textarea v-model="form.moTa" rows="3" placeholder="Ghi rõ điều kiện áp dụng, nhóm khách hàng hoặc ghi chú nội bộ..."></textarea>
          </label>
        </div>

        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

        <div class="form-actions">
          <button class="btn-light" @click="closeForm">Hủy</button>
          <button class="btn-primary" :disabled="saving" @click="requestSaveVoucher">
                {{ saving ? 'Đang lưu...' : form.id ? 'Lưu cập nhật' : 'Thêm mới' }}
          </button>
        </div>
      </div>
    </transition>

    <div class="table-card">
      <div class="table-header">
        <div>
          <h3>Danh sách phiếu giảm giá</h3>
          <p>Theo dõi số lượng, thời gian áp dụng và trạng thái từng voucher.</p>
        </div>
        <span class="result-pill">{{ vouchers.length }} kết quả</span>
      </div>

      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>#</th>
              <th>Mã</th>
              <th>Thông tin phiếu</th>
              <th>Loại</th>
              <th>Giá trị</th>
              <th>Điều kiện</th>
              <th>Sử dụng</th>
              <th>Thời gian</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>

          <tbody>
            <tr v-if="loading">
              <td colspan="10" class="empty">
                <div class="table-state">
                  <div class="spinner"></div>
                  Đang tải dữ liệu...
                </div>
              </td>
            </tr>

            <tr v-for="(item, index) in vouchers" :key="item.id">
              <td class="index-cell">{{ pageNo * pageSize + index + 1 }}</td>
              <td>
                <span class="code-pill">{{ item.maVoucher }}</span>
              </td>
              <td class="name-cell">
                <strong>{{ item.tenVoucher }}</strong>
                <small>{{ item.moTa || 'Chưa có mô tả' }}</small>
              </td>
              <td>
                <span :class="['type-pill', item.loaiGiamGia === 'phan_tram' ? 'percent' : 'money']">
                  {{ item.loaiGiamGia === 'phan_tram' ? 'Phần trăm' : 'Tiền mặt' }}
                </span>
              </td>
              <td class="value-cell">{{ formatDiscount(item) }}</td>
              <td class="condition-cell">
                <span>Đơn tối thiểu: <b>{{ formatMoney(item.giaTriDonHangToiThieu) }}</b></span>
                <span>Giảm tối đa: <b>{{ item.giaTriGiamToiDa ? formatMoney(item.giaTriGiamToiDa) : '-' }}</b></span>
              </td>
              <td class="usage-cell">
                <div class="usage-text">
                  <span>{{ item.soLuongDaDung || 0 }}/{{ item.soLuong || 0 }}</span>
                  <b>{{ getUsagePercent(item) }}%</b>
                </div>
                <div class="usage-bar">
                  <div :style="{ width: getUsagePercent(item) + '%' }"></div>
                </div>
              </td>
              <td class="date-cell">
                <span>{{ formatDate(item.ngayBatDau) }}</span>
                <small>đến</small>
                <span>{{ formatDate(item.ngayKetThuc) }}</span>
              </td>
              <td>
                <span :class="['badge', item.trangThai === 1 ? 'active' : 'inactive']">
                  {{ item.trangThai === 1 ? 'Hoạt động' : 'Ngừng' }}
                </span>
              </td>
              <td class="actions">
                <button class="edit" @click="openEditForm(item)">Sửa</button>
                <button class="danger" @click="openDeleteVoucherConfirm(item)">Xóa</button>
              </td>
            </tr>

            <tr v-if="!loading && vouchers.length === 0">
              <td colspan="10" class="empty">
                <div class="table-state empty-state">
                  <div class="empty-icon">%</div>
                  <strong>Không có phiếu giảm giá</strong>
                  <span>Hãy tạo voucher mới hoặc thay đổi từ khóa tìm kiếm.</span>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="pagination-card">
      <div class="page-size">
        <span>Hiển thị</span>
        <select v-model.number="pageSize" @change="handleSizeChange">
          <option :value="5">5</option>
          <option :value="10">10</option>
          <option :value="20">20</option>
        </select>
        <span>phiếu / trang</span>
      </div>

      <div class="page-actions">
        <button :disabled="pageNo === 0 || hasKeyword" @click="changePage(-1)">Trước</button>
        <span>Trang {{ pageNo + 1 }}</span>
        <button :disabled="vouchers.length < pageSize || hasKeyword" @click="changePage(1)">Sau</button>
      </div>
    </div>
    <Teleport to="body">
  <div v-if="confirmModal.show" class="voucher-confirm-overlay">
    <div class="voucher-confirm-modal">
      <div :class="['voucher-confirm-icon', confirmModal.type]">
        {{ confirmModal.icon }}
      </div>

      <div class="voucher-confirm-content">
        <span class="voucher-confirm-label">{{ confirmModal.label }}</span>
        <h3>{{ confirmModal.title }}</h3>
        <p>{{ confirmModal.message }}</p>

        <div v-if="confirmModal.code" class="voucher-confirm-code">
          {{ confirmModal.code }}
        </div>
      </div>

      <div class="voucher-confirm-actions">
        <button class="voucher-confirm-cancel" @click="closeConfirmModal">
          Hủy
        </button>

        <button
          :class="['voucher-confirm-submit', confirmModal.type]"
          :disabled="saving"
          @click="handleConfirmAction"
        >
          {{ saving ? 'Đang xử lý...' : confirmModal.confirmText }}
        </button>
      </div>
    </div>
  </div>
</Teleport>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useToast } from 'vue-toastification'
import {
  addVoucherService,
  deleteVoucherService,
  phanTrangVoucherService,
  searchVoucherService,
  updateVoucherService,
} from '@/service/VoucherService'

const toast = useToast()
const vouchers = ref([])
const pageNo = ref(0)
const pageSize = ref(5)
const keyword = ref('')
const showForm = ref(false)
const errorMessage = ref('')
const loading = ref(false)
const saving = ref(false)
const confirmModal = ref({
  show: false,
  type: 'update',
  icon: '!',
  label: '',
  title: '',
  message: '',
  code: '',
  confirmText: 'Xác nhận',
  payload: null,
})

const hasKeyword = computed(() => keyword.value.trim().length > 0)
const activeCount = computed(() => vouchers.value.filter((item) => item.trangThai === 1).length)
const usedQuantity = computed(() => vouchers.value.reduce((sum, item) => sum + Number(item.soLuongDaDung || 0), 0))
const totalQuantity = computed(() => vouchers.value.reduce((sum, item) => sum + Number(item.soLuong || 0), 0))
const remainingQuantity = computed(() => Math.max(totalQuantity.value - usedQuantity.value, 0))

const emptyForm = () => ({
  id: null,
  maVoucher: '',
  tenVoucher: '',
  loaiGiamGia: 'phan_tram',
  giaTriGiam: 1,
  giaTriDonHangToiThieu: 0,
  giaTriGiamToiDa: null,
  soLuong: 0,
  soLuongDaDung: 0,
  ngayBatDau: '',
  ngayKetThuc: '',
  moTa: '',
  trangThai: 1,
})

const form = ref(emptyForm())

const normalizeDateTime = (value) => {
  if (!value) return null
  return value.length === 16 ? `${value}:00` : value
}

const normalizeNumber = (value, defaultValue = 0) => {
  if (value === '' || value === null || value === undefined) return defaultValue
  return Number(value)
}

const buildPayload = () => ({
  maVoucher: form.value.maVoucher?.trim(),
  tenVoucher: form.value.tenVoucher?.trim(),
  loaiGiamGia: form.value.loaiGiamGia,
  giaTriGiam: normalizeNumber(form.value.giaTriGiam, 0),
  giaTriDonHangToiThieu: normalizeNumber(form.value.giaTriDonHangToiThieu, 0),
  giaTriGiamToiDa:
    form.value.giaTriGiamToiDa === '' || form.value.giaTriGiamToiDa === null
      ? null
      : Number(form.value.giaTriGiamToiDa),
  soLuong: normalizeNumber(form.value.soLuong, 0),
  soLuongDaDung: normalizeNumber(form.value.soLuongDaDung, 0),
  ngayBatDau: normalizeDateTime(form.value.ngayBatDau),
  ngayKetThuc: normalizeDateTime(form.value.ngayKetThuc),
  moTa: form.value.moTa,
  trangThai: Number(form.value.trangThai),
})

const fetchVouchers = async () => {
  loading.value = true
  try {
    vouchers.value = hasKeyword.value
      ? await searchVoucherService(keyword.value)
      : await phanTrangVoucherService(pageNo.value, pageSize.value)
  } catch (error) {
    toast.error(error.message || 'Không tải được danh sách phiếu giảm giá')
  } finally {
    loading.value = false
  }
}

const resetSearch = async () => {
  keyword.value = ''
  pageNo.value = 0
  await fetchVouchers()
}

const changePage = async (step) => {
  pageNo.value += step
  await fetchVouchers()
}

const handleSizeChange = async () => {
  pageNo.value = 0
  await fetchVouchers()
}

const openCreateForm = () => {
  form.value = emptyForm()
  errorMessage.value = ''
  showForm.value = true
}

const openEditForm = (item) => {
  form.value = {
    ...item,
    ngayBatDau: item.ngayBatDau ? item.ngayBatDau.slice(0, 16) : '',
    ngayKetThuc: item.ngayKetThuc ? item.ngayKetThuc.slice(0, 16) : '',
  }
  errorMessage.value = ''
  showForm.value = true
}

const closeForm = () => {
  showForm.value = false
  form.value = emptyForm()
  errorMessage.value = ''
}

const validateForm = () => {
  const payload = buildPayload()

  if (!payload.maVoucher) return 'Vui lòng nhập mã voucher.'
  if (payload.maVoucher.length > 30) return 'Mã voucher không được vượt quá 30 ký tự.'
  if (!payload.tenVoucher) return 'Vui lòng nhập tên voucher.'
  if (payload.tenVoucher.length > 200) return 'Tên voucher không được vượt quá 200 ký tự.'
  if (!['phan_tram', 'tien_mat'].includes(payload.loaiGiamGia)) return 'Loại giảm giá không hợp lệ.'
  if (!payload.giaTriGiam || payload.giaTriGiam <= 0) return 'Giá trị giảm phải lớn hơn 0.'
  if (payload.loaiGiamGia === 'phan_tram' && payload.giaTriGiam > 100) {
    return 'Giảm theo phần trăm không được vượt quá 100%.'
  }
  if (payload.giaTriDonHangToiThieu < 0) return 'Đơn hàng tối thiểu không được âm.'
  if (payload.giaTriGiamToiDa !== null && payload.giaTriGiamToiDa < 0) return 'Giảm tối đa không được âm.'
  if (payload.soLuong < 0 || payload.soLuongDaDung < 0) return 'Số lượng không được âm.'
  if (payload.soLuongDaDung > payload.soLuong) return 'Đã dùng không được lớn hơn số lượng.'
  if (!payload.ngayBatDau) return 'Vui lòng chọn ngày bắt đầu.'
  if (!payload.ngayKetThuc) return 'Vui lòng chọn ngày kết thúc.'
  if (payload.ngayBatDau >= payload.ngayKetThuc) return 'Ngày bắt đầu phải trước ngày kết thúc.'
  if (![0, 1].includes(payload.trangThai)) return 'Trạng thái không hợp lệ.'

  return ''
}

const requestSaveVoucher = async () => {
  errorMessage.value = validateForm()
  if (errorMessage.value) return

  if (form.value.id) {
    openUpdateVoucherConfirm()
    return
  }

  await executeSaveVoucher()
}

const executeSaveVoucher = async () => {
  saving.value = true

  try {
    if (form.value.id) {
      await updateVoucherService(form.value.id, buildPayload())
      toast.success('Cập nhật phiếu giảm giá thành công')
    } else {
      await addVoucherService(buildPayload())
      toast.success('Thêm phiếu giảm giá thành công')
    }

    closeForm()
    await fetchVouchers()
  } catch (error) {
    errorMessage.value = error.message || 'Lưu phiếu giảm giá thất bại'
  } finally {
    saving.value = false
  }
}

const removeVoucher = async (item) => {
  try {
    await deleteVoucherService(item.id)
    toast.success('Đã chuyển phiếu giảm giá sang ngừng hoạt động')
    await fetchVouchers()
  } catch (error) {
    toast.error(error.message || 'Xóa phiếu giảm giá thất bại')
  }
}

const openUpdateVoucherConfirm = () => {
  const payload = buildPayload()

  confirmModal.value = {
    show: true,
    type: 'update',
    icon: '✓',
    label: 'Xác nhận cập nhật',
    title: 'Lưu thay đổi phiếu giảm giá?',
    message: 'Các thông tin mới sẽ được cập nhật vào hệ thống và ảnh hưởng đến điều kiện áp dụng voucher.',
    code: payload.maVoucher || '',
    confirmText: 'Lưu cập nhật',
    payload: null,
  }
}

const openDeleteVoucherConfirm = (item) => {
  confirmModal.value = {
    show: true,
    type: 'delete',
    icon: '!',
    label: 'Xác nhận xóa',
    title: 'Chuyển phiếu sang ngừng hoạt động?',
    message: `Phiếu giảm giá "${item.tenVoucher || item.maVoucher}" sẽ không còn được áp dụng cho đơn hàng mới.`,
    code: item.maVoucher || '',
    confirmText: 'Xóa phiếu',
    payload: item,
  }
}

const closeConfirmModal = () => {
  confirmModal.value = {
    show: false,
    type: 'update',
    icon: '!',
    label: '',
    title: '',
    message: '',
    code: '',
    confirmText: 'Xác nhận',
    payload: null,
  }
}

const handleConfirmAction = async () => {
  const type = confirmModal.value.type
  const payload = confirmModal.value.payload

  closeConfirmModal()

  if (type === 'update') {
    await executeSaveVoucher()
    return
  }

  if (type === 'delete' && payload) {
    await removeVoucher(payload)
  }
}

const formatMoney = (value) => new Intl.NumberFormat('vi-VN').format(Number(value || 0)) + ' đ'
const formatDiscount = (item) => item.loaiGiamGia === 'phan_tram' ? `${item.giaTriGiam}%` : formatMoney(item.giaTriGiam)
const formatDate = (value) => value ? new Date(value).toLocaleString('vi-VN') : '-'
const getUsagePercent = (item) => {
  const total = Number(item.soLuong || 0)
  if (total <= 0) return 0
  const used = Number(item.soLuongDaDung || 0)
  return Math.min(Math.round((used / total) * 100), 100)
}

onMounted(fetchVouchers)
</script>

<style scoped>
.voucher-page {
  min-height: 100vh;
  padding: 28px;
  color: #0f172a;
  background:
    radial-gradient(circle at top left, rgba(37, 99, 235, 0.15), transparent 32rem),
    radial-gradient(circle at top right, rgba(16, 185, 129, 0.12), transparent 26rem),
    #f8fafc;
}

.voucher-hero {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
  padding: 30px;
  border-radius: 30px;
  color: #ffffff;
  background:
    linear-gradient(135deg, rgba(15, 23, 42, 0.95), rgba(30, 64, 175, 0.9)),
    linear-gradient(135deg, #2563eb, #10b981);
  box-shadow: 0 24px 62px rgba(15, 23, 42, 0.18);
  overflow: hidden;
}

.voucher-hero::before,
.voucher-hero::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
}

.voucher-hero::before {
  width: 220px;
  height: 220px;
  right: 110px;
  top: -120px;
}

.voucher-hero::after {
  width: 160px;
  height: 160px;
  right: -40px;
  bottom: -60px;
}

.voucher-hero > * {
  position: relative;
  z-index: 1;
}

.eyebrow,
.form-badge {
  display: inline-flex;
  width: fit-content;
  padding: 7px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 900;
  letter-spacing: 0.02em;
}

.eyebrow {
  margin-bottom: 13px;
  color: #bbf7d0;
  background: rgba(255, 255, 255, 0.12);
}

.voucher-hero h2 {
  margin: 0;
  font-size: clamp(32px, 4vw, 48px);
  font-weight: 950;
  letter-spacing: -0.05em;
}

.voucher-hero p {
  max-width: 620px;
  margin: 10px 0 0;
  color: #dbeafe;
  line-height: 1.7;
}

.hero-button {
  min-width: 190px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin: 18px 0;
}

.stat-card,
.toolbar-card,
.form-card,
.table-card,
.pagination-card {
  border: 1px solid #e2e8f0;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 18px 46px rgba(15, 23, 42, 0.07);
  backdrop-filter: blur(14px);
}

.stat-card {
  padding: 18px;
  border-radius: 24px;
  position: relative;
  overflow: hidden;
}

.stat-card::after {
  content: '';
  position: absolute;
  width: 84px;
  height: 84px;
  right: -24px;
  top: -24px;
  border-radius: 50%;
  background: #dbeafe;
}

.stat-card.success::after { background: #dcfce7; }
.stat-card.warning::after { background: #fef3c7; }
.stat-card.purple::after { background: #ede9fe; }

.stat-card span,
.stat-card strong,
.stat-card small {
  position: relative;
  z-index: 1;
  display: block;
}

.stat-card span {
  color: #64748b;
  font-size: 13px;
  font-weight: 800;
}

.stat-card strong {
  margin-top: 8px;
  color: #0f172a;
  font-size: 28px;
  font-weight: 950;
}

.stat-card small {
  margin-top: 2px;
  color: #94a3b8;
}

.stat-card.success strong { color: #16a34a; }
.stat-card.warning strong { color: #d97706; }
.stat-card.purple strong { color: #7c3aed; }

.toolbar-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  margin-bottom: 18px;
  border-radius: 24px;
}

.search-box {
  position: relative;
  flex: 1;
}

.search-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #64748b;
  font-size: 20px;
}

.search-box input {
  padding-left: 43px;
}

.toolbar-actions {
  display: flex;
  gap: 10px;
}

.form-card {
  margin-bottom: 18px;
  padding: 22px;
  border-radius: 28px;
}

.form-title {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 18px;
}

.form-badge {
  margin-bottom: 10px;
  color: #2563eb;
  background: #dbeafe;
}

.form-title h3,
.table-header h3 {
  margin: 0;
  color: #0f172a;
  font-size: 21px;
  font-weight: 950;
}

.form-title p,
.table-header p {
  margin: 5px 0 0;
  color: #64748b;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.form-grid label span {
  display: block;
  margin-bottom: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 900;
}

.full {
  grid-column: 1 / -1;
}

input,
select,
textarea {
  width: 100%;
  border: 1px solid #dbe3ef;
  border-radius: 15px;
  padding: 12px 13px;
  outline: none;
  color: #0f172a;
  background: #ffffff;
  transition: border-color 0.16s ease, box-shadow 0.16s ease, transform 0.16s ease;
}

input:focus,
select:focus,
textarea:focus {
  border-color: #60a5fa;
  box-shadow: 0 0 0 4px rgba(96, 165, 250, 0.16);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 18px;
}

.error-message {
  margin: 14px 0 0;
  padding: 12px 14px;
  border-radius: 16px;
  color: #991b1b;
  background: #fee2e2;
  font-weight: 800;
}

.table-card {
  overflow: hidden;
  border-radius: 28px;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 20px 22px;
  border-bottom: 1px solid #e2e8f0;
}

.result-pill {
  padding: 8px 12px;
  border-radius: 999px;
  color: #2563eb;
  background: #dbeafe;
  font-size: 13px;
  font-weight: 900;
}

.table-wrap {
  width: 100%;
  overflow-x: auto;
}

table {
  width: 100%;
  min-width: 1180px;
  border-collapse: collapse;
}

th {
  padding: 14px 16px;
  color: #64748b;
  background: #f8fafc;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  text-align: left;
}

td {
  padding: 16px;
  border-top: 1px solid #eef2f7;
  vertical-align: middle;
  color: #334155;
}

tbody tr {
  transition: background 0.16s ease;
}

tbody tr:hover {
  background: #f8fafc;
}

.index-cell {
  color: #94a3b8;
  font-weight: 900;
}

.code-pill,
.type-pill,
.badge {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 950;
  white-space: nowrap;
}

.code-pill {
  padding: 8px 10px;
  color: #2563eb;
  background: #dbeafe;
}

.name-cell strong,
.name-cell small {
  display: block;
}

.name-cell strong {
  color: #0f172a;
  font-weight: 900;
}

.name-cell small {
  max-width: 260px;
  margin-top: 5px;
  color: #94a3b8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.type-pill {
  padding: 7px 10px;
}

.type-pill.percent {
  color: #7c3aed;
  background: #ede9fe;
}

.type-pill.money {
  color: #047857;
  background: #d1fae5;
}

.value-cell {
  color: #0f172a;
  font-weight: 950;
}

.condition-cell span,
.date-cell span,
.date-cell small {
  display: block;
  white-space: nowrap;
}

.condition-cell span,
.date-cell small {
  color: #64748b;
  font-size: 12px;
}

.condition-cell b,
.date-cell span {
  color: #0f172a;
  font-weight: 800;
}

.usage-cell {
  min-width: 140px;
}

.usage-text {
  display: flex;
  justify-content: space-between;
  margin-bottom: 7px;
  color: #64748b;
  font-size: 12px;
  font-weight: 800;
}

.usage-text b {
  color: #0f172a;
}

.usage-bar {
  height: 8px;
  overflow: hidden;
  border-radius: 999px;
  background: #e2e8f0;
}

.usage-bar div {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #2563eb, #10b981);
}

.badge {
  padding: 7px 10px;
}

.badge.active {
  color: #166534;
  background: #dcfce7;
}

.badge.inactive {
  color: #991b1b;
  background: #fee2e2;
}

.actions {
  display: flex;
  gap: 8px;
}

.actions button {
  padding: 9px 12px;
  border-radius: 12px;
}

.actions .edit {
  color: #0369a1;
  background: #e0f2fe;
}

.actions .danger {
  color: #be123c;
  background: #ffe4e6;
}

.empty {
  padding: 34px;
  text-align: center;
}

.table-state {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #64748b;
  font-weight: 800;
}

.empty-state {
  flex-direction: column;
  gap: 8px;
}

.empty-state strong {
  color: #0f172a;
  font-size: 18px;
}

.empty-state span {
  color: #64748b;
}

.empty-icon {
  width: 60px;
  height: 60px;
  display: grid;
  place-items: center;
  border-radius: 22px;
  color: #2563eb;
  background: #dbeafe;
  font-size: 26px;
  font-weight: 950;
}

.spinner {
  width: 24px;
  height: 24px;
  border: 3px solid #dbeafe;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

.pagination-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-top: 18px;
  padding: 16px;
  border-radius: 24px;
}

.page-size,
.page-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #64748b;
  font-weight: 800;
}

.page-size select {
  width: auto;
  padding: 9px 34px 9px 12px;
}

button {
  border: none;
  cursor: pointer;
  font-weight: 900;
  transition: transform 0.16s ease, box-shadow 0.16s ease, background 0.16s ease;
}

.btn-primary,
.btn-light,
.page-actions button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 15px;
  padding: 12px 16px;
}

.btn-primary {
  color: #ffffff;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  box-shadow: 0 12px 26px rgba(37, 99, 235, 0.24);
}

.btn-light,
.page-actions button {
  color: #0f172a;
  background: #e2e8f0;
}

button:hover:not(:disabled) {
  transform: translateY(-1px);
}

button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  transform: none !important;
}

.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .form-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 780px) {
  .voucher-page {
    padding: 16px;
  }

  .voucher-hero,
  .toolbar-card,
  .form-title,
  .table-header,
  .pagination-card {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-actions,
  .page-actions {
    width: 100%;
  }

  .toolbar-actions button,
  .page-actions button {
    flex: 1;
  }

  .form-grid,
  .stat-grid {
    grid-template-columns: 1fr;
  }
}

.voucher-confirm-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  padding: 24px;
  background: rgba(15, 23, 42, 0.62);
  backdrop-filter: blur(9px);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: voucherFadeIn 0.18s ease;
}

.voucher-confirm-modal {
  width: 100%;
  max-width: 460px;
  padding: 30px;
  border-radius: 30px;
  background:
    radial-gradient(circle at top right, rgba(99, 102, 241, 0.13), transparent 14rem),
    #ffffff;
  border: 1px solid rgba(226, 232, 240, 0.95);
  box-shadow: 0 32px 90px rgba(15, 23, 42, 0.3);
  animation: voucherModalPop 0.22s ease;
}

.voucher-confirm-icon {
  width: 66px;
  height: 66px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  font-size: 34px;
  font-weight: 950;
  margin-bottom: 18px;
}

.voucher-confirm-icon.update {
  background: linear-gradient(135deg, #22c55e, #16a34a);
  box-shadow: 0 16px 34px rgba(22, 163, 74, 0.3);
}

.voucher-confirm-icon.delete {
  background: linear-gradient(135deg, #fb7185, #dc2626);
  box-shadow: 0 16px 34px rgba(220, 38, 38, 0.32);
}

.voucher-confirm-label {
  display: inline-flex;
  width: fit-content;
  margin-bottom: 10px;
  padding: 6px 12px;
  border-radius: 999px;
  color: #4338ca;
  background: #eef2ff;
  font-size: 12px;
  font-weight: 900;
}

.voucher-confirm-content h3 {
  margin: 0 0 10px;
  color: #0f172a;
  font-size: 24px;
  font-weight: 950;
  letter-spacing: -0.03em;
}

.voucher-confirm-content p {
  margin: 0;
  color: #64748b;
  line-height: 1.65;
  font-size: 15px;
}

.voucher-confirm-code {
  width: fit-content;
  margin-top: 16px;
  padding: 10px 14px;
  border-radius: 14px;
  color: #1e293b;
  background: #f8fafc;
  border: 1px dashed #cbd5e1;
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 0.04em;
}

.voucher-confirm-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 28px;
}

.voucher-confirm-cancel,
.voucher-confirm-submit {
  border: none;
  padding: 12px 18px;
  border-radius: 15px;
  cursor: pointer;
  font-weight: 900;
  transition: 0.18s ease;
}

.voucher-confirm-cancel {
  color: #334155;
  background: #f1f5f9;
}

.voucher-confirm-cancel:hover {
  background: #e2e8f0;
}

.voucher-confirm-submit {
  color: #ffffff;
}

.voucher-confirm-submit.update {
  background: linear-gradient(135deg, #22c55e, #16a34a);
  box-shadow: 0 14px 30px rgba(22, 163, 74, 0.24);
}

.voucher-confirm-submit.delete {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  box-shadow: 0 14px 30px rgba(220, 38, 38, 0.28);
}

.voucher-confirm-submit:hover {
  transform: translateY(-1px);
}

.voucher-confirm-submit:disabled {
  opacity: 0.65;
  cursor: not-allowed;
  transform: none;
}

@keyframes voucherFadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

@keyframes voucherModalPop {
  from {
    opacity: 0;
    transform: translateY(14px) scale(0.96);
  }

  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@media (max-width: 520px) {
  .voucher-confirm-modal {
    padding: 24px;
    border-radius: 24px;
  }

  .voucher-confirm-actions {
    flex-direction: column-reverse;
  }

  .voucher-confirm-cancel,
  .voucher-confirm-submit {
    width: 100%;
  }
}
</style>
