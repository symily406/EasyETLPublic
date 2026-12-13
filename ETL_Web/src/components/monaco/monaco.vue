<template>
	<div ref="codeEditorRef" class="code-editor"></div>
</template>

<script>
	import * as monaco from 'monaco-editor'

	export default {
		name: 'CodeEditor',

		props: {
			value: {
				type: String,
				default: ''
			},
			language: {
				type: String,
				default: 'sql'
			},
			readOnly: {
				type: Boolean,
				default: false
			},
			fontSize: {
				type: Number,
				default: 14
			},
			height: {
				type: String,
				default: '400px'
			},
			enableSaveShortcut: {
				type: Boolean,
				default: true
			}
		},

		data() {
			return {
				monacoEditor: null,
				internalChange: false
			}
		},

		watch: {
			value(newVal) {
				if (this.monacoEditor && !this.internalChange) {
					if (newVal !== this.monacoEditor.getValue()) {
						const pos = this.monacoEditor.getPosition()
						this.monacoEditor.setValue(newVal || '')
						if (pos) this.monacoEditor.setPosition(pos)
					}
				}
				this.internalChange = false
			},

			language(newLang) {
				if (this.monacoEditor) {
					const model = this.monacoEditor.getModel()
					if (model) monaco.editor.setModelLanguage(model, newLang)
				}
			},

			readOnly(val) {
				if (this.monacoEditor) {
					this.monacoEditor.updateOptions({
						readOnly: val
					})
				}
			},

			fontSize(val) {
				if (this.monacoEditor) {
					this.monacoEditor.updateOptions({
						fontSize: val
					})
				}
			}
		},

		mounted() {
			this.$nextTick(() => {
				this.initMonaco()
			})
		},

		beforeDestroy() {
			if (this.monacoEditor) {
				const model = this.monacoEditor.getModel()
				if (model) model.dispose()
				this.monacoEditor.dispose()
				this.monacoEditor = null
			}
		},

		methods: {
			initMonaco() {
				// SQL 中文补全
				this.registerSqlCompletion()

				this.monacoEditor = monaco.editor.create(this.$refs.codeEditorRef, {
					theme: 'vs',
					value: this.value || '',
					language: this.language,
					readOnly: this.readOnly,
					fontSize: this.fontSize,

					automaticLayout: true,
					folding: true,
					foldingStrategy: 'auto',
					showFoldingControls: 'always',
					scrollBeyondLastLine: false,
					lineNumbers: 'on',
					lineNumbersMinChars: 4,
					renderLineHighlight: 'all',
					minimap: {
						enabled: false
					},
					scrollbar: {
						verticalScrollbarSize: 8,
						horizontalScrollbarSize: 8
					},
					quickSuggestions: true,
					suggestOnTriggerCharacters: true,
					tabCompletion: 'on',
					codeLens: true
				})

				// 内容变化 → v-model
				this.monacoEditor.onDidChangeModelContent(() => {
					this.internalChange = true
					this.$emit('input', this.monacoEditor.getValue())
					this.$emit('change', this.monacoEditor.getValue())
				})

				// Ctrl + S 保存
				if (this.enableSaveShortcut) {
					this.monacoEditor.addCommand(
						monaco.KeyMod.CtrlCmd | monaco.KeyCode.KeyS,
						() => {
							this.$emit('save', this.monacoEditor.getValue())
						}
					)
				}

				this.$emit('ready', this.monacoEditor)
			},

			registerSqlCompletion() {
				monaco.languages.registerCompletionItemProvider('sql', {
					provideCompletionItems: function(model, position) {
						var word = model.getWordUntilPosition(position)
						var range = {
							startLineNumber: position.lineNumber,
							endLineNumber: position.lineNumber,
							startColumn: word.startColumn,
							endColumn: word.endColumn
						}

						var keywords = [{
								label: 'SELECT',
								detail: '数据查询语句'
							},
							{
								label: 'FROM',
								detail: '指定数据表'
							},
							{
								label: 'WHERE',
								detail: '条件过滤'
							},
							{
								label: 'GROUP BY',
								detail: '数据分组'
							},
							{
								label: 'ORDER BY',
								detail: '结果排序'
							},
							{
								label: 'HAVING',
								detail: '分组后过滤'
							},
							{
								label: 'INSERT INTO',
								detail: '插入数据'
							},
							{
								label: 'UPDATE',
								detail: '更新数据'
							},
							{
								label: 'DELETE FROM',
								detail: '删除数据'
							},
							{
								label: 'CREATE TABLE',
								detail: '创建表'
							},
							{
								label: 'ALTER TABLE',
								detail: '修改表结构'
							},
							{
								label: 'DROP TABLE',
								detail: '删除表'
							},
							{
								label: 'JOIN',
								detail: '连接查询'
							},
							{
								label: 'LEFT JOIN',
								detail: '左连接'
							},
							{
								label: 'RIGHT JOIN',
								detail: '右连接'
							},
							{
								label: 'INNER JOIN',
								detail: '内连接'
							},
							{
								label: 'LIMIT',
								detail: '限制返回条数'
							},
							{
								label: 'OFFSET',
								detail: '偏移量'
							},
							{
								label: 'DISTINCT',
								detail: '去重'
							},
							{
								label: 'AS',
								detail: '别名'
							},
							{
								label: 'AND',
								detail: '逻辑与'
							},
							{
								label: 'OR',
								detail: '逻辑或'
							},
							{
								label: 'NOT',
								detail: '逻辑非'
							},
							{
								label: 'IN',
								detail: '范围内匹配'
							},
							{
								label: 'LIKE',
								detail: '模糊匹配'
							},
							{
								label: 'IS NULL',
								detail: '空值判断'
							},
							{
								label: 'BETWEEN',
								detail: '区间判断'
							},
							{
								label: 'CASE',
								detail: '条件分支'
							},
							{
								label: 'WHEN',
								detail: '条件分支条件'
							},
							{
								label: 'THEN',
								detail: '条件分支结果'
							},
							{
								label: 'ELSE',
								detail: '条件分支默认'
							},
							{
								label: 'END',
								detail: '结束条件分支'
							},
							{
								label: 'COUNT',
								detail: '计数函数'
							},
							{
								label: 'SUM',
								detail: '求和函数'
							},
							{
								label: 'AVG',
								detail: '平均值函数'
							},
							{
								label: 'MAX',
								detail: '最大值函数'
							},
							{
								label: 'MIN',
								detail: '最小值函数'
							},
							{
								label: 'IFNULL',
								detail: '空值替换'
							},
							{
								label: 'COALESCE',
								detail: '返回第一个非空值'
							},
							{
								label: 'DATE_FORMAT',
								detail: '日期格式化'
							},
							{
								label: 'NOW',
								detail: '当前时间'
							},
							{
								label: 'UNION',
								detail: '合并结果集'
							},
							{
								label: 'UNION ALL',
								detail: '合并结果集（不去重）'
							},
							{
								label: 'EXPLAIN',
								detail: '执行计划'
							}
						]

						var suggestions = []
						for (var i = 0; i < keywords.length; i++) {
							suggestions.push({
								label: keywords[i].label,
								kind: monaco.languages.CompletionItemKind.Keyword,
								insertText: keywords[i].label,
								detail: keywords[i].detail,
								documentation: {
									value: '**' + keywords[i].label + '**\n\n' + keywords[i].detail
								},
								range: range
							})
						}

						return {
							suggestions: suggestions
						}
					},
					triggerCharacters: [' ']
				})
			},

			// 对外方法
			format() {
				if (this.monacoEditor) {
					var action = this.monacoEditor.getAction('editor.action.formatDocument')
					if (action) action.run()
				}
			},

			getValue() {
				if (this.monacoEditor) {
					return this.monacoEditor.getValue()
				}
				return ''
			},

			setValue(val) {
				if (this.monacoEditor) {
					this.monacoEditor.setValue(val || '')
				}
			},

			getSelection() {
				if (!this.monacoEditor) return ''
				var sel = this.monacoEditor.getSelection()
				if (!sel) return ''
				return this.monacoEditor.getModel().getValueInRange(sel)
			},

			insertText(text) {
				if (!this.monacoEditor) return
				var sel = this.monacoEditor.getSelection()
				if (!sel) return
				var range = new monaco.Range(
					sel.startLineNumber,
					sel.startColumn,
					sel.endLineNumber,
					sel.endColumn
				)
				this.monacoEditor.executeEdits('', [{
					range: range,
					text: text,
					forceMoveMarkers: true
				}])
			}
		}
	}
</script>

<style scoped>
	.code-editor {
		width: 100%;
		height: 100%;
		text-align: left;
	}
</style>