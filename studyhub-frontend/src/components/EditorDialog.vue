<script setup>
defineProps({ title: String, error: String, busy: Boolean, submitLabel: { type: String, default: '保存' }, disableSubmit: Boolean })
const open = defineModel({ type: Boolean })
defineEmits(['submit'])
</script>

<template>
  <el-dialog v-model="open" :title="title" width="min(480px, calc(100vw - 28px))" align-center
    :close-on-click-modal="false" :close-on-press-escape="!busy" :show-close="!busy" destroy-on-close>
    <form class="editor-form" @submit.prevent="$emit('submit')">
      <slot />
      <el-alert v-if="error" :title="error" type="error" role="alert" :closable="false" />
      <div class="dialog-actions">
        <el-button :disabled="busy" @click="open = false">取消</el-button>
        <el-button type="primary" native-type="submit" :loading="busy" :disabled="disableSubmit">{{ submitLabel }}</el-button>
      </div>
    </form>
  </el-dialog>
</template>
