<template>
  <router-view></router-view>
</template>




<script setup>
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'

const store = useStore()
const router = useRouter()

</script>