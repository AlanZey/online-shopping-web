<template>
  <div class="add-box">
    <h2>发布新商品</h2>
    
    <div class="form-item">
      <label>商品名称 <span class="required">*</span></label>
      <input v-model="form.name" placeholder="请输入商品名称，例如：iPhone 15" />
    </div>

    <div class="form-item">
      <label>商品价格 <span class="required">*</span></label>
      <input v-model="form.price" type="number" step="0.01" placeholder="请输入价格，例如：5999.00" />
    </div>

    <div class="form-item">
      <label>库存数量 <span class="required">*</span></label>
      <input v-model="form.stock" type="number" placeholder="请输入初始库存" />
    </div>

    <div class="form-item">
      <label>商品描述</label>
      <textarea v-model="form.description" placeholder="请输入商品描述信息..."></textarea>
    </div>

    <div class="form-item">
      <label>商品主图 <span class="required">*</span></label>
      <input type="file" @change="handleFileUpload" accept="image/*" class="file-input" />
      <!-- 图片预览 -->
      <div v-if="previewUrl" class="preview-container">
        <img :src="previewUrl" class="preview-img" />
        <span class="success-text">✅ 图片已上传</span>
      </div>
    </div>

    <button @click="submitProduct" class="submit-btn" :disabled="isSubmitting">
      {{ isSubmitting ? '提交中...' : '提交商品' }}
    </button>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import request from '../api/request'
import { useRouter } from 'vue-router'

const router = useRouter()
const isSubmitting = ref(false)

// 表单数据
const form = reactive({
  name: '',
  price: null,
  stock: 0,
  description: '',
  imageUrl: ''
})

// 用于本地预览的 URL
const previewUrl = ref('')

// 处理图片选择并上传
const handleFileUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 1. 生成本地预览地址
  previewUrl.value = URL.createObjectURL(file)

  // 2. 构建 FormData 准备上传
  const formData = new FormData()
  formData.append('file', file)

  try {
    // 🌟 重点修复：这里不要手动加 headers，axios 会自动处理 multipart/form-data
    const imgUrl = await request.post('/upload/image', formData)
    
    // 后端返回的相对路径（如 /uploads/uuid.jpg）存入表单
    form.imageUrl = imgUrl
    // alert('图片上传成功！') 
  } catch (error) {
    alert('图片上传失败，请检查后端是否启动或跨域是否解决')
    previewUrl.value = '' // 失败清空预览
  }
}

// 提交完整商品信息
const submitProduct = async () => {
  // 基础校验
  if (!form.name) return alert('请输入商品名称')
  if (!form.price || form.price <= 0) return alert('请输入正确的价格')
  if (form.stock === null || form.stock < 0) return alert('请输入正确的库存')
  if (!form.imageUrl) return alert('请先上传商品图片')

  isSubmitting.value = true
  try {
    await request.post('/products', form)
    alert('🎉 商品发布成功！')
    router.push('/') // 发布成功后跳转回首页查看
  } catch (error) {
    console.error(error)
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
.add-box { 
  max-width: 600px; 
  margin: 30px auto; 
  padding: 30px; 
  border: 1px solid #ebeef5; 
  border-radius: 8px; 
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}
h2 { text-align: center; margin-top: 0; margin-bottom: 25px; color: #333; }

.form-item { margin-bottom: 20px; display: flex; flex-direction: column; gap: 8px; }
.form-item label { font-weight: bold; font-size: 14px; color: #555; }
.required { color: #e4393c; }

input, textarea { 
  padding: 10px; 
  border: 1px solid #dcdfe6; 
  border-radius: 4px; 
  font-size: 14px;
  transition: border-color 0.2s;
}
input:focus, textarea:focus { border-color: #42b983; outline: none; }
textarea { resize: vertical; min-height: 80px; }
.file-input { border: none; padding: 0; margin-top: 5px; }

.preview-container { margin-top: 10px; display: flex; align-items: center; gap: 10px; }
.preview-img { width: 120px; height: 120px; object-fit: cover; border-radius: 6px; border: 1px solid #eee; }
.success-text { color: #42b983; font-size: 14px; font-weight: bold; }

.submit-btn { 
  width: 100%; 
  padding: 12px; 
  background: #42b983; 
  color: white; 
  border: none; 
  border-radius: 4px; 
  cursor: pointer; 
  font-size: 16px; 
  font-weight: bold;
  margin-top: 10px;
  transition: background 0.2s;
}
.submit-btn:hover { background: #3aa876; }
.submit-btn:disabled { background: #a0d8bf; cursor: not-allowed; }
</style>