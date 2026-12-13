<template>
	<div class="login-page">
		<!-- 全局背景 -->
		<div class="global-bg">
			<div class="bg-glow glow-1"></div>
			<div class="bg-glow glow-2"></div>
		</div>

		<!-- 登录容器（左右分栏） -->
		<div class="login-container" v-loading="loading" :style="{opacity: loading ? 0.9 : 1}">
			<!-- 左侧图片区域 -->
			<div class="login-image">
				<img src="https://picsum.photos/id/48/600/800" alt="大数据科技背景" class="tech-image" loading="lazy">
				<!-- 图片叠加文字 -->
				<div class="image-overlay">
					<div class="brand">
						<div class="brand-icon">
							<i class="el-icon-data-line"></i>
						</div>
						<div class="brand-text">
							<h2>EasyETL</h2>
							<p>一站式大数据集成与治理平台</p>
						</div>
					</div>
					<!-- 功能介绍列表 -->
					<ul class="feature-list">
						<li v-for="(item, index) in features" :key="index">
							<span class="feature-icon"><i :class="item.icon"></i></span>
							<div class="feature-desc">
								<strong>{{ item.name }}</strong>
								<em>{{ item.desc }}</em>
							</div>
						</li>
					</ul>
				</div>
			</div>

			<!-- 右侧登录表单区域 -->
			<div class="login-form-wrapper">
				<div class="login-content">
					<!-- Logo -->
					<div class="login-logo">
						<i class="el-icon-database"></i>
						<span>EasyETL</span>
					</div>
					<div class="login-title">欢迎登录</div>
					<!-- 登录表单 -->
					<el-form ref="loginFormRef" :model="loginForm" :rules="rules" class="form-container">
						<el-form-item label="" prop="userName" class="form-item">
							<el-input v-model="loginForm.userName" autocomplete="off" placeholder="请输入用户名"
								prefix-icon="el-icon-user" class="custom-input">
							</el-input>
						</el-form-item>

						<el-form-item label="" prop="inputPassword" class="form-item">
							<el-input v-model="loginForm.inputPassword" type="password" autocomplete="off"
								placeholder="请输入密码" prefix-icon="el-icon-lock" class="custom-input" show-password>
							</el-input>
						</el-form-item>

						<!-- 登录按钮 -->
						<el-row class="login-btn-row">
							<el-button type="primary" class="login-button" @click="onSubmit" :loading="loading">
								<span>登 录</span>
							</el-button>
						</el-row>
					</el-form>
				</div>
			</div>
		</div>

		<!-- 验证码组件（精致样式） -->
		<Verify captchaType="blockPuzzle" @success="verifySucced" :imgSize="{ width: '280px', height: '130px' }"
			ref="verifyRef" :customStyle="{
        '--verify-bg-color': 'rgba(255, 255, 255, 0.95)',
        '--verify-border-radius': '6px',
        '--verify-shadow': '0 4px 16px rgba(0, 122, 255, 0.15)',
        '--verify-border': '1px solid rgba(0, 191, 255, 0.15)'
      }"></Verify>
	</div>
</template>
<script>
	import Verify from "@/components/verifition/Verify";
	import {
		setMenuIndex,
		setToken,
		setRefreshToken,
		setName,
		setLeval,
		setRoutePath,
		setIsExternal,
		setUrl,
		setPlatformName,
		setReadOnly
	} from "@/utils/localStore.js";
	export default {
		components: {
			Verify
		},
		props: {

		},
		data() {
			return {
				showCaptchaMask: false,
				rules: {
					userName: [{
						required: true,
						message: '请输入用户名',
						trigger: 'blur'
					}],
					inputPassword: [{
						required: true,
						message: '请输入密码',
						trigger: 'blur'
					}]
				},
				loading: false,
				captchaType: 'blockPuzzle',
				captchaTypes: ['blockPuzzle', 'clickWord'],
				loginForm: {
					userName: 'admin',
					password: '',
					inputPassword: 'EasyETL@2026',
					checkCode: '',
				},
				// 平台核心能力介绍
				features: [{
						name: '数据同步',
						desc: '多源异构数据高效集成，稳定可靠',
						icon: 'el-icon-refresh'
					},
					{
						name: '数据治理',
						desc: '全流程数据质量管控与标准落地',
						icon: 'el-icon-s-check'
					},
					{
						name: '实时开发',
						desc: '流批一体的实时数据任务开发',
						icon: 'el-icon-magic-stick'
					},
					{
						name: '数据源管理',
						desc: '统一接入配置，多类型数据源纳管',
						icon: 'el-icon-coin'
					},
					{
						name: '元数据管理',
						desc: '数据资产全景洞察与血缘分析',
						icon: 'el-icon-collection'
					}
				],
				image: '',
				code: '',
			}
		},
		beforeCreate() {
			document.querySelector("html").setAttribute("style", "background: #001529;");
			document.querySelector("body").setAttribute("style", "background: #001529;");
		},
		created() {
			let that = this;
			this.$store.commit("global/global/setTableWidth");
			if (window.innerWidth <= 1280) {
				this.$store.commit("global/global/setIsCollapse", true);
			}
			this.initCaptcha();
			document.onkeydown = function(e) { //事件对象兼容
				let e1 = e || event || window.event || arguments.callee.caller.arguments[0];
				if (e1 && e1.keyCode == 13) {
					that.onSubmit();
				}
			}
		},
		methods: {
			initCaptcha() {
				this.$nextTick(() => {
					this.$refs.verifyRef.refresh();
				});
			},
			verifySucced(params) {
				this.$refs['loginFormRef'].validate((valid) => {
					if (valid) {
						let sendParams = {
							"userName": this.loginForm.userName,
							"password": this.$md5(this.loginForm.inputPassword),
							"captchaVerification": params.captchaVerification,
						}
						if (this.loading) {
							return;
						}
						this.loading = true;
						this.$store.dispatch('system/login/login', sendParams).then(res => {
							this.loading = false;
							let {
								token,
								refreshToken,
								name,
								leval,
								routePath,
								isExternal,
								url,
								platformName,
								isReadOnly
							} = res.data;
							setToken(token);
							setRefreshToken(refreshToken);
							setName(name);
							setLeval(leval);
							setReadOnly(isReadOnly);
							if (routePath) {
								setRoutePath(routePath);
								setIsExternal(isExternal);
								setUrl(url);
							}
							setPlatformName(platformName);
							setMenuIndex(0);
							this.$store.commit("global/global/setPlatformName", platformName);
							this.$router.push({
								"path": "/index"
							});
						}).catch(error => {
							this.initCaptcha();
							this.loading = false;
						});
					} else {
						console.log('验证失败!');
						this.initCaptcha();
						return false;
					}
				});
			},
			onSubmit: function() {
				let that = this;
				this.$refs['loginFormRef'].validate((valid) => {
					if (valid) {
						this.$refs.verifyRef.show();
					} else {
						console.log('验证失败!');
						this.initCaptcha();
						return false;
					}
				});
			}
		}
	}
</script>
<style lang="scss" scoped>
	.login-page {
		position: relative;
		width: 100%;
		height: 100vh;
		overflow: hidden;
		display: flex;
		align-items: center;
		justify-content: center;

		// 全局背景
		.global-bg {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			background-image:
				linear-gradient(rgba(0, 122, 255, 0.04) 1px, transparent 1px),
				linear-gradient(90deg, rgba(0, 122, 255, 0.04) 1px, transparent 1px);
			background-size: 40px 40px;
			z-index: 1;
			overflow: hidden;

			.bg-glow {
				position: absolute;
				border-radius: 50%;
				filter: blur(90px);
				opacity: 0.5;
			}

			.glow-1 {
				width: 480px;
				height: 480px;
				top: -160px;
				left: -120px;
				background: radial-gradient(circle, rgba(24, 144, 255, 0.22), transparent 70%);
			}

			.glow-2 {
				width: 520px;
				height: 520px;
				bottom: -180px;
				right: -140px;
				background: radial-gradient(circle, rgba(0, 191, 255, 0.18), transparent 70%);
			}
		}

		// 登录容器（左右分栏）
		.login-container {
			position: relative;
			z-index: 2;
			width: 85%;
			max-width: 1040px;
			height: 580px;
			background: #ffffff;
			border-radius: 14px;
			box-shadow: 0 8px 40px rgba(0, 30, 60, 0.10);
			display: flex;
			overflow: hidden;
			transition: all 0.3s ease;
			border: 1px solid rgba(0, 122, 255, 0.08);
			animation: fade-up 0.6s ease both;

			&:hover {
				box-shadow: 0 14px 48px rgba(0, 30, 60, 0.14);
			}
		}

		// 左侧图片区域
		.login-image {
			width: 46%;
			height: 100%;
			position: relative;
			overflow: hidden;

			.tech-image {
				width: 100%;
				height: 100%;
				object-fit: cover;
				transition: transform 6s ease-in-out;

				&:hover {
					transform: scale(1.03);
				}
			}

			// 图片叠加层
			.image-overlay {
				position: absolute;
				top: 0;
				left: 0;
				width: 100%;
				height: 100%;
				background: linear-gradient(150deg, rgba(0, 21, 41, 0.88) 0%, rgba(0, 60, 120, 0.78) 60%, rgba(0, 90, 160, 0.72) 100%);
				display: flex;
				flex-direction: column;
				justify-content: center;
				padding: 32px 36px;
				color: #ffffff;
				box-sizing: border-box;

				// 品牌区
				.brand {
					display: flex;
					align-items: center;
					margin-bottom: 22px;

					.brand-icon {
						width: 46px;
						height: 46px;
						border-radius: 12px;
						background: linear-gradient(135deg, #1890ff, #00cfff);
						display: flex;
						align-items: center;
						justify-content: center;
						margin-right: 14px;
						flex-shrink: 0;
						box-shadow: 0 4px 14px rgba(0, 150, 255, 0.35);

						i {
							font-size: 26px;
							color: #ffffff;
						}
					}

					.brand-text {
						h2 {
							font-size: 26px;
							font-weight: 700;
							margin: 0 0 4px;
							line-height: 1.2;
							letter-spacing: 0.5px;
							text-shadow: 0 1px 6px rgba(0, 0, 0, 0.2);
						}

						p {
							font-size: 13px;
							opacity: 0.85;
							margin: 0;
							letter-spacing: 1px;
						}
					}
				}

				// 功能介绍列表
				.feature-list {
					list-style: none;
					margin: 0;
					padding: 0;

					li {
						display: flex;
						align-items: center;
						padding: 9px 12px;
						margin-bottom: 8px;
						border-radius: 8px;
						background: rgba(255, 255, 255, 0.07);
						border: 1px solid rgba(255, 255, 255, 0.08);
						backdrop-filter: blur(4px);
						transition: all 0.25s ease;
						animation: fade-up 0.6s ease both;

						@for $i from 1 through 5 {
							&:nth-child(#{$i}) {
								animation-delay: #{$i * 0.08 + 0.2}s;
							}
						}

						&:hover {
							background: rgba(255, 255, 255, 0.14);
							border-color: rgba(0, 191, 255, 0.35);
							transform: translateX(4px);
						}

						.feature-icon {
							width: 32px;
							height: 32px;
							border-radius: 8px;
							background: rgba(0, 191, 255, 0.18);
							display: flex;
							align-items: center;
							justify-content: center;
							margin-right: 12px;
							flex-shrink: 0;

							i {
								font-size: 17px;
								color: #6fd3ff;
							}
						}

						.feature-desc {
							display: flex;
							flex-direction: column;
							line-height: 1.35;

							strong {
								font-size: 14px;
								font-weight: 600;
								color: #ffffff;
							}

							em {
								font-style: normal;
								font-size: 12px;
								color: rgba(255, 255, 255, 0.7);
							}
						}
					}
				}
			}
		}

		// 右侧登录表单区域
		.login-form-wrapper {
			width: 54%;
			height: 100%;
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 30px;
		}

		.login-content {
			width: 100%;
			max-width: 340px;
		}

		// Logo样式
		.login-logo {
			display: flex;
			align-items: center;
			justify-content: center;
			margin-bottom: 8px;

			i {
				font-size: 30px;
				color: #1890ff;
				margin-right: 10px;
				text-shadow: 0 0 15px rgba(24, 144, 255, 0.15);
			}

			span {
				font-size: 24px;
				font-weight: 700;
				background: linear-gradient(90deg, #1890ff, #0056b3);
				-webkit-background-clip: text;
				background-clip: text;
				color: transparent;
			}
		}

		// 登录标题
		.login-title {
			font-size: 15px;
			color: #8c9bb5;
			text-align: center;
			margin-bottom: 28px;
			font-weight: 400;
			letter-spacing: 2px;
		}

		// 表单容器
		.form-container {
			width: 100%;
		}

		// 表单项
		.form-item {
			margin-bottom: 18px;
		}

		// 自定义输入框
		.custom-input {
			height: 44px;
			border-radius: 8px;
			border: 1px solid #e0e7ff;
			transition: all 0.2s ease;

			&:focus-within {
				border-color: #1890ff;
				box-shadow: 0 0 0 3px rgba(24, 144, 255, 0.1);
				outline: none;
			}

			.el-input__prefix {
				color: #1890ff;
				font-size: 16px;
			}

			.el-input__inner {
				font-size: 14px;
				letter-spacing: 0.3px;
				padding: 0 12px;
			}
		}

		// 登录按钮行
		.login-btn-row {
			margin-top: 14px;
		}

		// 登录按钮
		.login-button {
			width: 100%;
			height: 44px;
			border-radius: 8px;
			font-size: 15px;
			letter-spacing: 4px;
			background: linear-gradient(90deg, #1890ff, #0056b3);
			border: none;
			transition: all 0.2s ease;
			box-shadow: 0 4px 12px rgba(24, 144, 255, 0.2);

			&:hover {
				background: linear-gradient(90deg, #096dd9, #003a70);
				transform: translateY(-1px);
				box-shadow: 0 6px 16px rgba(24, 144, 255, 0.28);
			}

			&:active {
				transform: translateY(0);
				box-shadow: 0 2px 8px rgba(24, 144, 255, 0.15);
			}
		}
	}

	@keyframes fade-up {
		from {
			opacity: 0;
			transform: translateY(16px);
		}

		to {
			opacity: 1;
			transform: translateY(0);
		}
	}

	// 响应式设计 - 适配小屏幕
	@media (max-width: 992px) {
		.login-container {
			flex-direction: column;
			height: auto;
			max-width: 420px;
			margin: 30px auto;
		}

		.login-image {
			width: 100%;
			height: auto;

			.image-overlay {
				padding: 24px;
				position: relative;
				background: linear-gradient(150deg, rgba(0, 21, 41, 0.9) 0%, rgba(0, 60, 120, 0.85) 100%);

				.brand {
					margin-bottom: 16px;

					.brand-text {
						h2 {
							font-size: 22px;
						}
					}
				}

				.feature-list li {
					padding: 7px 10px;
					margin-bottom: 6px;

					.feature-desc {
						em {
							display: none;
						}
					}
				}
			}
		}

		.login-form-wrapper {
			width: 100%;
			padding: 25px;
		}

		.login-logo {
			margin-bottom: 6px;

			i {
				font-size: 26px;
			}

			span {
				font-size: 20px;
			}
		}

		.login-title {
			font-size: 14px;
			margin-bottom: 22px;
		}
	}

	@media (max-width: 576px) {
		.login-container {
			width: 94%;
			margin: 20px auto;
			border-radius: 10px;
		}

		.login-form-wrapper {
			padding: 20px;
		}
	}
</style>