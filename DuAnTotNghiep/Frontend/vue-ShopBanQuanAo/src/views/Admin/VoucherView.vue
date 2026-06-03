<template>
  <div class="voucher-container">
    <div class="page-header">
      <div>
        <h2>Phiếu giảm giá</h2>
        <p>Quản lý đầy đủ thêm, sửa, xóa, tìm kiếm và kiểm tra dữ liệu voucher.</p>
      </div>
      <button class="btn-primary" @click="openCreateForm">+ Thêm phiếu giảm giá</button>
    </div>

    <div class="toolbar">
      <input v-model="keyword" @keyup.enter="fetchVouchers" placeholder="Tìm mã, tên hoặc loại giảm giá..." />
      <button class="btn-primary" @click="fetchVouchers">Tìm kiếm</button>
      <button class="btn-light" @click="resetSearch">Làm mới</button>
    </div>

    <div v-if="showForm" class="form-card">
      <div class="form-title">
        <h3>{{ form.id ? 'Cập nhật phiếu giảm giá' : 'Thêm phiếu giảm giá' }}</h3>
        <button class="btn-light" @click="closeForm">Đóng</button>
      </div>

      <div class="form-grid">
        <label>
          Mã voucher *
          <input v-model.trim="form.maVoucher" maxlength="30" placeholder="VD: vc001" />
        </label>

        <label>
          Tên voucher *
          <input v-model.trim="form.tenVoucher" maxlength="200" placeholder="VD: Giảm 10%" />
        </label>

        <label>
          Loại giảm giá *
          <select v-model="form.loaiGiamGia">
            <option value="phan_tram">Phần trăm</option>
            <option value="tien_mat">Tiền mặt</option>
          </select>
        </label>

        <label>
          Giá trị giảm *
          <input type="number" min="1" step="1000" v-model.number="form.giaTriGiam" />
        </label>

        <label>
          Đơn hàng tối thiểu
          <input type="number" min="0" step="1000" v-model.number="form.giaTriDonHangToiThieu" />
        </label>

        <label>
          Giảm tối đa
          <input type="number" min="0" step="1000" v-model.number="form.giaTriGiamToiDa" />
        </label>

        <label>
          Số lượng
          <input type="number" min="0" v-model.number="form.soLuong" />
        </label>

        <label>
          Đã dùng
          <input type="number" min="0" v-model.number="form.soLuongDaDung" />
        </label>

        <label>
          Ngày bắt đầu *
          <input type="datetime-local" v-model="form.ngayBatDau" />
        </label>

        <label>
          Ngày kết thúc *
          <input type="datetime-local" v-model="form.ngayKetThuc" />
        </label>

        <label>
          Trạng thái
          <select v-model.number="form.trangThai">
            <option :value="1">Hoạt động</option>
            <option :value="0">Ngừng hoạt động</option>
          </select>
        </label>

        <label class="full">
          Mô tả
          <textarea v-model="form.moTa" rows="3" placeholder="Điều kiện áp dụng..."></textarea>
        </label>
      </div>

      <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

      <div class="form-actions">
        <button class="btn-light" @click="closeForm">Hủy</button>
        <button class="btn-primary" :disabled="saving" @click="saveVoucher">
          {{ saving ? 'Đang lưu...' : form.id ? 'Lưu cập nhật' : 'Thêm mới' }}
        </button>
      </div>
    </div>

    <div class="table-card">
      <table>
        <thead>
          <tr>
            <th>#</th>
            <th>Mã</th>
            <th>Tên phiếu</th>
            <th>Loại</th>
            <th>Giá trị</th>
            <th>Đơn tối thiểu</th>
            <th>Giảm tối đa</th>
            <th>Số lượng</th>
            <th>Đã dùng</th>
            <th>Thời gian</th>
            <th>Trạng thái</th>
            <th>Thao tác</th>
          </tr>
        </thead>

        <tbody>
          <tr v-if="loading">
            <td colspan="12" class="empty">Đang tải dữ liệu...</td>
          </tr>

          <tr v-for="(item, index) in vouchers" :key="item.id">
            <td>{{ pageNo * pageSize + index + 1 }}</td>
            <td class="code">{{ item.maVoucher }}</td>
            <td>{{ item.tenVoucher }}</td>
            <td>{{ item.loaiGiamGia === 'phan_tram' ? 'Phần trăm' : 'Tiền mặt' }}</td>
            <td>{{ formatDiscount(item) }}</td>
            <td>{{ formatMoney(item.giaTriDonHangToiThieu) }}</td>
            <td>{{ item.giaTriGiamToiDa ? formatMoney(item.giaTriGiamToiDa) : '-' }}</td>
            <td>{{ item.soLuong }}</td>
            <td>{{ item.soLuongDaDung }}</td>
            <td>{{ formatDate(item.ngayBatDau) }} → {{ formatDate(item.ngayKetThuc) }}</td>
            <td>
              <span :class="['badge', item.trangThai === 1 ? 'active' : 'inactive']">
                {{ item.trangThai === 1 ? 'Hoạt động' : 'Ngừng' }}
              </span>
            </td>
            <td class="actions">
              <button @click="openEditForm(item)">Sửa</button>
              <button class="danger" @click="removeVoucher(item)">Xóa</button>
            </td>
          </tr>

          <tr v-if="!loading && vouchers.length === 0">
            <td colspan="12" class="empty">Không có phiếu giảm giá</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <div>
        Hiển thị
        <select v-model.number="pageSize" @change="handleSizeChange">
          <option :value="5">5</option>
          <option :value="10">10</option>
          <option :value="20">20</option>
        </select>
        phiếu / trang
      </div>

      <div class="page-actions">
        <button :disabled="pageNo === 0 || hasKeyword" @click="changePage(-1)">Trước</button>
        <span>Trang {{ pageNo + 1 }}</span>
        <button :disabled="vouchers.length < pageSize || hasKeyword" @click="changePage(1)">Sau</button>
      </div>
    </div>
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

const hasKeyword = computed(() => keyword.value.trim().length > 0)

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

const saveVoucher = async () => {
  errorMessage.value = validateForm()
  if (errorMessage.value) return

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
  if (!confirm(`Chuyển phiếu giảm giá ${item.maVoucher} sang ngừng hoạt động?`)) return

  try {
    await deleteVoucherService(item.id)
    toast.success('Đã chuyển phiếu giảm giá sang ngừng hoạt động')
    await fetchVouchers()
  } catch (error) {
    toast.error(error.message || 'Xóa phiếu giảm giá thất bại')
  }
}

const formatMoney = (value) => new Intl.NumberFormat('vi-VN').format(Number(value || 0)) + ' đ'
const formatDiscount = (item) => item.loaiGiamGia === 'phan_tram' ? `${item.giaTriGiam}%` : formatMoney(item.giaTriGiam)
const formatDate = (value) => value ? new Date(value).toLocaleString('vi-VN') : '-'

onMounted(fetchVouchers)
</script>

<style scoped>
.voucher-container {
  padding: 24px;
  min-height: 100vh;
  background: #f8fafc;
  color: #0f172a;
}

.page-header,
.toolbar,
.pagination,
.form-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}

.page-header h2,
.form-title h3 {
  margin: 0;
  font-weight: 800;
}

.page-header p {
  margin: 4px 0 0;
  color: #64748b;
}

.toolbar,
.form-card,
.table-card {
  background: #fff;
  padding: 16px;
  border-radius: 16px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
}

.form-card,
.table-card {
  margin-bottom: 18px;
}

.toolbar input {
  flex: 1;
  min-width: 280px;
}

input,
select,
textarea {
  width: 100%;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  padding: 10px 12px;
  outline: none;
}

button {
  border: none;
  border-radius: 10px;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary {
  background: #2563eb;
  color: #fff;
}

.btn-light {
  background: #e2e8f0;
  color: #0f172a;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.form-grid label {
  font-weight: 700;
  color: #334155;
}

.form-grid label input,
.form-grid label select,
.form-grid label textarea {
  margin-top: 6px;
  font-weight: 400;
}

.full {
  grid-column: 1 / -1;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
}

.error-message {
  color: #dc2626;
  font-weight: 700;
  margin-top: 12px;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th {
  text-align: left;
  background: #f1f5f9;
  color: #475569;
  font-size: 0.84rem;
  text-transform: uppercase;
}

th,
td {
  padding: 12px;
  border-bottom: 1px solid #e2e8f0;
  vertical-align: middle;
}

.code {
  font-weight: 800;
  color: #2563eb;
}

.badge {
  border-radius: 999px;
  padding: 5px 10px;
  font-size: 0.82rem;
  font-weight: 800;
}

.badge.active {
  background: #dcfce7;
  color: #166534;
}

.badge.inactive {
  background: #fee2e2;
  color: #991b1b;
}

.actions {
  display: flex;
  gap: 8px;
}

.actions button {
  background: #e0f2fe;
  color: #0369a1;
}

.actions .danger {
  background: #fee2e2;
  color: #b91c1c;
}

.empty {
  text-align: center;
  color: #64748b;
  padding: 30px;
}

.page-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

@media (max-width: 900px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .page-header,
  .toolbar,
  .pagination,
  .form-title {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
