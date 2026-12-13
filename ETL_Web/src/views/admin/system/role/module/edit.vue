<template>
	<eForm ref="eFormRef" :dialogTitle="dialogTitle" :dialogWidth="dialogWidth" :dialogTop="dialogTop"
		:dialogHeight="dialogHeight" @eventCallBack="eventCallBack" />
</template>
<script>
	import {
		dialogMixin
	} from "@/mixins/mixins";
	import eForm from './form';
	export default {
		name: 'roleEdit',
		components: {
			eForm
		},
		props: {

		},
		mixins: [dialogMixin],
		methods: {
			edit(row) {
				const eForm = this.$refs['eFormRef'];
				eForm.dialogVisible = true;
				eForm.form = this.$app.initFormData(eForm.form, row);
				eForm.form.rId = row.id;
				eForm.dataScopeOrgId = row.dataScopeOrgId ? row.dataScopeOrgId.split(",") : [];
				eForm.dataScopeStaff = row.dataScopeStaff ? row.dataScopeStaff.split(",") : [];
				eForm.tempDataScopeStaff = eForm.dataScopeStaff;
				eForm.form.dataPermissionType = row.dataPermissionType.toString();
			},
			eventCallBack(eventType) {
				this.$emit('eventCallBack', eventType);
			}
		}
	}
</script>
<style scoped="scoped">
</style>