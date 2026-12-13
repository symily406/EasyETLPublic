<template>
	<eForm ref="eFormRef" :dialogTitle="dialogTitle" :dialogWidth="dialogWidth" :dialogTop="dialogTop" :dialogHeight="dialogHeight" @eventCallBack="eventCallBack" />
</template>
<script>
	import {dialogMixin} from "@/mixins/mixins";
	import eForm from './form';
	export default{
		name: 'companyEdit',
		components: {
			eForm
		},
		props: {

		},
		mixins: [dialogMixin],
		methods: {
			edit(row){
				const eForm=this.$refs['eFormRef'];
				eForm.dialogVisible=true;
				eForm.province=row.province;
				eForm.county=row.county;
				eForm.city=row.city;
				eForm.form=this.$app.initFormData(eForm.form,row);
			},
			eventCallBack(eventType) {
				this.$emit('eventCallBack',eventType);
			}
		}
	}
</script>
<style scoped="scoped">
</style>
