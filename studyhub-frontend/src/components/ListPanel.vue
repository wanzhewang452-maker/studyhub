<script setup>
import EmptyState from './EmptyState.vue'
defineProps({ title: String, pager: Object, emptyTitle: String, emptyDescription: String })
</script>

<template>
  <section class="surface list-panel" :aria-busy="pager.loading">
    <div class="section-title list-title"><h2>{{ title }}</h2><span v-if="!pager.error" class="count-pill">{{ pager.total }} 条</span></div>
    <div v-if="$slots.filters" class="list-filters"><slot name="filters" /></div>
    <div v-if="pager.error" class="panel-feedback" role="alert"><el-alert :title="pager.error" type="error" :closable="false" /><el-button @click="pager.load()">重试</el-button></div>
    <div v-else-if="pager.loading" class="panel-feedback"><el-skeleton :rows="4" animated /><span class="sr-only" role="status">正在加载</span></div>
    <EmptyState v-else-if="!pager.list.length" :title="emptyTitle" :description="emptyDescription" />
    <slot v-else :rows="pager.list" />
    <div v-if="!pager.error && pager.total" class="list-footer">
      <span>共 {{ pager.total }} 条</span>
      <el-pagination layout="prev, pager, next" :pager-count="5" :current-page="pager.page" :page-size="pager.pageSize" :total="pager.total" :disabled="pager.loading" @current-change="pager.go" />
      <el-select class="page-size" :model-value="pager.pageSize" aria-label="每页条数" :disabled="pager.loading" @change="pager.resize">
        <el-option v-for="size in [5, 10, 20, 50]" :key="size" :value="size" :label="`${size} 条 / 页`" />
      </el-select>
    </div>
  </section>
</template>
