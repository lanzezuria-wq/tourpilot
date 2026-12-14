<script setup>
import {ref, onMounted} from 'vue'
import { getTourRoutes } from './api/tourRoute';

const routes = ref([])
const loading = ref(true)
const error = ref('')


onMounted(async() =>{
  try{
    routes.value = await getTourRoutes()
  }catch{
    error.value = '线路加载失败,请稍后再试.'
  }finally{
      loading.value = false
  }
})

</script>

<template>
      <main>
        <h1>旅游路线</h1>

        <p v-if="loading">正在加载....</p>
        <p v-else-if="error">{{ error }}</p>
        <p v-else-if="routes.length ===0">暂无线路</p>

        <ul v-else>
            <li v-for="route in routes" :key="route.id">
              {{ route.name }} · {{ route.destination }} · {{ route.days }} 天
            </li>
        </ul>
      </main>
</template>
