<template>
  <div class="add-box">
    <div class="heading">
      <div>
        <p class="eyebrow">PRODUCT MANAGEMENT</p>
        <h1>{{ isEdit ? '编辑商品' : '发布新商品' }}</h1>
      </div>
      <button class="back" @click="$router.push('/sales')">返回后台</button>
    </div>

    <div class="form-item">
      <label>商品名称 <span>*</span></label>
      <input v-model.trim="form.name" placeholder="例如：无线蓝牙耳机" />
    </div>

    <div class="form-row">
      <div class="form-item">
        <label>商品价格 <span>*</span></label>
        <input v-model.number="form.price" type="number" min="0.01" step="0.01" placeholder="199.00" />
      </div>
      <div class="form-item">
        <label>库存数量 <span>*</span></label>
        <input v-model.number="form.stock" type="number" min="0" placeholder="100" />
      </div>
    </div>

    <div class="form-item">
      <label>商品描述</label>
      <textarea v-model.trim="form.description" placeholder="填写商品卖点、规格等信息"></textarea>
    </div>

    <div class="form-item">
      <label>商品主图</label>
      <input type="file" accept="image/*" class="file-input" @change="handleFileUpload" />
      <div v-if="previewUrl" class="preview-container">
        <img :src="previewUrl" class="preview-img" />
        <span>{{ form.imageUrl ? '图片已上传' : '正在上传...' }}</span>
      </div>
    </div>

    <button class="submit-btn" @click="submitProduct" :disabled="isSubmitting || uploading">
      {{ isSubmitting ? '正在保存...' : (isEdit ? '保存修改' : '发布商品') }}
    </button>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'

const route = useRoute()
const router = useRouter()
const isSubmitting = ref(false)
const uploading = ref(false)
const isEdit = computed(() => Boolean(route.query.id))

const form = reactive({
  name: '',
  price: null,
  stock: 0,
  description: '',
  imageUrl: ''
})
const previewUrl = ref('')

const loadProduct = async () => {
  if (!isEdit.value) return
  const product = await request.get(`/products/${route.query.id}`)
  Object.assign(form, product)
  previewUrl.value = getImageUrl(product.imageUrl)
}

const handleFileUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  uploading.value = true
  previewUrl.value = URL.createObjectURL(file)
  form.imageUrl = ''
  const formData = new FormData()
  formData.append('file', file)
  try {
    form.imageUrl = await request.post('/upload/image', formData)
  } finally {
    uploading.value = false
  }
}

const submitProduct = async () => {
  if (!form.name) return alert('请输入商品名称')
  if (!form.price || form.price <= 0) return alert('请输入正确的价格')
  if (form.stock === null || form.stock < 0) return alert('请输入正确的库存')
  if (!form.imageUrl) return alert('请上传商品图片')

  isSubmitting.value = true
  try {
    if (isEdit.value) {
      await request.put(`/products/${route.query.id}`, form)
      alert('商品修改成功')
    } else {
      await request.post('/products', form)
      alert('商品发布成功')
    }
    router.push('/sales')
  } finally {
    isSubmitting.value = false
  }
}

const getImageUrl = (url) => {
  if (!url) return ''
  return url.startsWith('http') ? url : `http://localhost:8080${url}`
}

onMounted(loadProduct)
</script>

<style scoped>
.add-box { max-width: 720px; margin: 20px auto; padding: 32px; border: 1px solid #e8ebf0; border-radius: 16px; background: white; box-shadow: 0 12px 38px rgba(23, 32, 51, .07); }
.heading { display: flex; justify-content: space-between; align-items: end; margin-bottom: 28px; }
.eyebrow { margin: 0 0 8px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 32px; }
.back { padding: 9px 16px; border: 1px solid #d6dbe3; border-radius: 8px; background: white; color: #596273; cursor: pointer; }
.form-item { display: flex; flex: 1; flex-direction: column; gap: 8px; margin-bottom: 20px; }
.form-row { display: flex; gap: 18px; }
label { color: #596273; font-size: 14px; font-weight: 700; }
label span { color: #e74c3c; }
input, textarea { box-sizing: border-box; width: 100%; padding: 11px 12px; border: 1px solid #d6dbe3; border-radius: 8px; font-size: 14px; }
input:focus, textarea:focus { border-color: #f39c12; outline: none; }
textarea { min-height: 110px; resize: vertical; }
.file-input { border: 0; padding: 0; }
.preview-container { display: flex; gap: 14px; align-items: center; margin-top: 10px; color: #4f7d68; font-size: 13px; }
.preview-img { width: 130px; height: 105px; border: 1px solid #e8ebf0; border-radius: 9px; object-fit: cover; }
.submit-btn { width: 100%; padding: 14px; border: 0; border-radius: 9px; background: #f39c12; color: white; font-size: 16px; font-weight: 700; cursor: pointer; }
.submit-btn:disabled { opacity: .6; cursor: wait; }
@media (max-width: 600px) {
  .heading, .form-row { flex-direction: column; align-items: stretch; gap: 12px; }
}
</style>
