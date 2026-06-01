import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'

export function useCrudDialog(options) {
  const {
    createDefaultForm,
    loadList,
    createItem,
    updateItem,
    deleteItem,
    getDeleteId = row => row.id,
    getDeleteName = row => row.name || row.title || row.id,
    deleteLabel = '记录',
    onLoaded,
    beforeEdit,
    beforeSubmit,
    afterSubmit
  } = options

  const tableData = ref([])
  const dialogVisible = ref(false)
  const isEdit = ref(false)
  const formRef = ref()
  const form = reactive(createDefaultForm())

  const loadData = async (...args) => {
    const res = await loadList(...args)
    const data = res?.data?.records || res?.data || []
    tableData.value = data
    if (onLoaded) {
      onLoaded(data, res)
    }
    return res
  }

  const handleAdd = () => {
    isEdit.value = false
    Object.assign(form, createDefaultForm())
    dialogVisible.value = true
  }

  const handleEdit = (row) => {
    isEdit.value = true
    Object.assign(form, createDefaultForm(), beforeEdit ? beforeEdit(row) : row)
    dialogVisible.value = true
  }

  const handleDelete = async (row) => {
    await ElMessageBox.confirm(`确认删除${deleteLabel}“${getDeleteName(row)}”吗？`, '删除确认', {
      type: 'warning'
    })
    await deleteItem(getDeleteId(row), row)
    ElMessage.success('删除成功')
    await loadData()
  }

  const handleSubmit = async () => {
    await formRef.value?.validate()
    if (beforeSubmit) {
      await beforeSubmit({ form, isEdit: isEdit.value })
    }
    const payload = { ...form }
    if (isEdit.value) {
      await updateItem(payload)
      ElMessage.success(`${deleteLabel}更新成功`)
    } else {
      await createItem(payload)
      ElMessage.success(`${deleteLabel}新增成功`)
    }
    dialogVisible.value = false
    if (afterSubmit) {
      await afterSubmit({ form, isEdit: isEdit.value })
    }
    await loadData()
  }

  return {
    tableData,
    dialogVisible,
    isEdit,
    formRef,
    form,
    loadData,
    handleAdd,
    handleEdit,
    handleDelete,
    handleSubmit
  }
}
