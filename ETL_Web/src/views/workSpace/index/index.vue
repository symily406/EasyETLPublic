<template>
	<div class="work-space-index-container">
		<keep-alive>
			<transition>
				<router-view></router-view>
			</transition>
		</keep-alive>
	</div>
</template>
<script>

</script>
<style scoped="scoped">
.work-space-index-container {
	width: 100%;
	height: 100%;
	overflow: hidden;

	/* keep-alive + transition 包裹层需占满高度，否则子组件 height:100% 失效 */
	>>> .keep-alive,
	>>> .fade-enter-active,
	>>> .fade-leave-active {
		height: 100%;
	}
}
</style>