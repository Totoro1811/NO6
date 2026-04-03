<template>
	<div>
		<el-dialog modal-class="edit_form_modal" class="edit_form" v-model="formVisible" :title="formTitle" width="50%"
			destroy-on-close :fullscreen='false'>
			<el-form class="formModel_form" ref="formRef" :model="form" :rules="rules">
				<el-row>
					<el-col :span="24">
						<el-form-item label="通知编号" prop="tongzhibianhao">
							<el-input class="list_inp" v-model="form.tongzhibianhao" :readonly="true" placeholder="通知编号" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="医生账号" prop="yishengzhanghao">
							<el-input class="list_inp" v-model="form.yishengzhanghao" placeholder="医生账号" type="text"
								:readonly="!isAdd || disabledForm.yishengzhanghao ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="电话" prop="dianhua">
							<el-input class="list_inp" v-model="form.dianhua" placeholder="电话" type="text"
								:readonly="!isAdd || disabledForm.dianhua ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="就诊时间" prop="jiuzhenshijian">
							<el-date-picker class="list_date" v-model="form.jiuzhenshijian" format="YYYY-MM-DD HH:mm:ss"
								value-format="YYYY-MM-DD HH:mm:ss" type="datetime"
								:readonly="!isAdd || disabledForm.jiuzhenshijian ? true : false" placeholder="请选择就诊时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知时间" prop="tongzhishijian">
							<el-date-picker class="list_date" v-model="form.tongzhishijian" format="YYYY-MM-DD HH:mm:ss"
								value-format="YYYY-MM-DD HH:mm:ss" type="datetime"
								:readonly="!isAdd || disabledForm.tongzhishijian ? true : false" placeholder="请选择通知时间" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" placeholder="账号" type="text"
								:readonly="!isAdd || disabledForm.zhanghao ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="手机" prop="shouji">
							<el-input class="list_inp" v-model="form.shouji" placeholder="手机" type="text"
								:readonly="!isAdd || disabledForm.shouji ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="通知备注" prop="tongzhibeizhu">
							<el-input class="list_inp" v-model="form.tongzhibeizhu" placeholder="通知备注" type="text"
								:readonly="!isAdd || disabledForm.tongzhibeizhu ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="12">
						<el-form-item label="通知类型" prop="tongzhitype">
							<el-select class="list_inp" v-model="form.tongzhitype" placeholder="通知类型"
								:readonly="!isAdd || disabledForm.tongzhitype ? true : false">
								<el-option label="预约成功通知" :value="1"></el-option>
								<el-option label="就诊前一天提醒" :value="2"></el-option>
								<el-option label="就诊前2小时提醒" :value="3"></el-option>
							</el-select>
						</el-form-item>
					</el-col>

					<el-col :span="12">
						<el-form-item label="发送状态" prop="sendstatus">
							<el-select class="list_inp" v-model="form.sendstatus" placeholder="发送状态"
								:readonly="!isAdd || disabledForm.sendstatus ? true : false">
								<el-option label="待发送" :value="0"></el-option>
								<el-option label="发送中" :value="1"></el-option>
								<el-option label="发送成功" :value="2"></el-option>
								<el-option label="发送失败" :value="3"></el-option>
							</el-select>
						</el-form-item>
					</el-col>

					<el-col :span="12">
						<el-form-item label="重试次数" prop="retrycount">
							<el-input-number class="list_inp" v-model="form.retrycount" :min="0" :max="10"
								:readonly="!isAdd || disabledForm.retrycount ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="12">
						<el-form-item label="最大重试次数" prop="maxretrycount">
							<el-input-number class="list_inp" v-model="form.maxretrycount" :min="1" :max="10"
								:readonly="!isAdd || disabledForm.maxretrycount ? true : false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="最后发送时间" prop="lastsendtime">
							<el-date-picker class="list_date" v-model="form.lastsendtime" format="YYYY-MM-DD HH:mm:ss"
								value-format="YYYY-MM-DD HH:mm:ss" type="datetime"
								:readonly="!isAdd || disabledForm.lastsendtime ? true : false" placeholder="请选择最后发送时间" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="错误信息" prop="errormessage">
							<el-input class="list_inp" v-model="form.errormessage" placeholder="错误信息" type="textarea"
								:rows="2" :readonly="!isAdd || disabledForm.errormessage ? true : false" />
						</el-form-item>
					</el-col>

				</el-row>
			</el-form>
			<template #footer v-if="isAdd || type == 'logistics' || type == 'reply'">
				<span class="formModel_btn_box">
					<el-button class="cancel_btn" @click="closeClick">取消</el-button>
					<el-button class="confirm_btn" type="primary" @click="save">
						提交
					</el-button>
				</span>
			</template>
		</el-dialog>
	</div>
</template>
<script setup>
import {
	reactive,
	ref,
	getCurrentInstance,
	nextTick,
	computed,
	defineEmits
} from 'vue'
import {
	useStore
} from 'vuex';
const store = useStore()
const user = computed(() => store.getters['user/session'])
const context = getCurrentInstance()?.appContext.config.globalProperties;
const emit = defineEmits(['formModelChange'])
//基础信息
const tableName = 'jiuzhentongzhi'
const formName = '就诊通知'
//基础信息
//form表单
const form = ref({})
const disabledForm = ref({
	tongzhibianhao: false,
	yishengzhanghao: false,
	dianhua: false,
	jiuzhenshijian: false,
	tongzhishijian: false,
	zhanghao: false,
	shouji: false,
	tongzhibeizhu: false,
	tongzhitype: false,
	sendstatus: false,
	retrycount: false,
	maxretrycount: false,
	lastsendtime: false,
	errormessage: false,
})
const formVisible = ref(false)
const isAdd = ref(false)
const formTitle = ref('')

const rules = ref({
	tongzhibianhao: [
	],
	yishengzhanghao: [
	],
	dianhua: [
	],
	jiuzhenshijian: [
	],
	tongzhishijian: [
	],
	zhanghao: [
	],
	shouji: [
	],
	tongzhibeizhu: [
	],
})
//表单验证

const formRef = ref(null)
const id = ref(0)
const type = ref('')

//获取唯一标识
const getUUID = () => {
	return new Date().getTime();
}
//重置
const resetForm = () => {
	form.value = {
		tongzhibianhao: getUUID(),
		yishengzhanghao: '',
		dianhua: '',
		jiuzhenshijian: '',
		tongzhishijian: '',
		zhanghao: '',
		shouji: '',
		tongzhibeizhu: '',
		tongzhitype: 1,
		sendstatus: 0,
		retrycount: 0,
		maxretrycount: 3,
		lastsendtime: '',
		errormessage: '',
	}
}
//获取info
const getInfo = () => {
	context?.$http({
		url: `${tableName}/info/${id.value}`,
		method: 'get'
	}).then(res => {
		let reg = new RegExp('../../../file', 'g')
		form.value = res.data.data
		formVisible.value = true
	})
}
const crossRow = ref('')
const crossTable = ref('')
const crossTips = ref('')
const crossColumnName = ref('')
const crossColumnValue = ref('')
//初始化
const init = (formId = null, formType = 'add', formNames = '', row = null, table = null, statusColumnName = null, tips = null, statusColumnValue = null) => {
	resetForm()
	form.value.tongzhishijian = context?.$toolUtil.getCurDateTime()
	if (formId) {
		id.value = formId
		type.value = formType
	}
	if (formType == 'add') {
		isAdd.value = true
		formTitle.value = '新增' + formName
		formVisible.value = true
	} else if (formType == 'info') {
		isAdd.value = false
		formTitle.value = '查看' + formName
		getInfo()
	} else if (formType == 'edit') {
		isAdd.value = true
		formTitle.value = '修改' + formName
		getInfo()
	}
	else if (formType == 'cross') {
		isAdd.value = true
		formTitle.value = formNames
		// getInfo()
		for (let x in row) {
			if (x == 'tongzhibianhao') {
				form.value.tongzhibianhao = row[x];
				disabledForm.value.tongzhibianhao = true;
				continue;
			}
			if (x == 'yishengzhanghao') {
				form.value.yishengzhanghao = row[x];
				disabledForm.value.yishengzhanghao = true;
				continue;
			}
			if (x == 'dianhua') {
				form.value.dianhua = row[x];
				disabledForm.value.dianhua = true;
				continue;
			}
			if (x == 'jiuzhenshijian') {
				form.value.jiuzhenshijian = row[x];
				disabledForm.value.jiuzhenshijian = true;
				continue;
			}
			if (x == 'tongzhishijian') {
				form.value.tongzhishijian = row[x];
				disabledForm.value.tongzhishijian = true;
				continue;
			}
			if (x == 'zhanghao') {
				form.value.zhanghao = row[x];
				disabledForm.value.zhanghao = true;
				continue;
			}
			if (x == 'shouji') {
				form.value.shouji = row[x];
				disabledForm.value.shouji = true;
				continue;
			}
			if (x == 'tongzhibeizhu') {
				form.value.tongzhibeizhu = row[x];
				disabledForm.value.tongzhibeizhu = true;
				continue;
			}
			if (x == 'tongzhitype') {
				form.value.tongzhitype = row[x];
				disabledForm.value.tongzhitype = true;
				continue;
			}
			if (x == 'sendstatus') {
				form.value.sendstatus = row[x];
				disabledForm.value.sendstatus = true;
				continue;
			}
			if (x == 'retrycount') {
				form.value.retrycount = row[x];
				disabledForm.value.retrycount = true;
				continue;
			}
			if (x == 'maxretrycount') {
				form.value.maxretrycount = row[x];
				disabledForm.value.maxretrycount = true;
				continue;
			}
			if (x == 'lastsendtime') {
				form.value.lastsendtime = row[x];
				disabledForm.value.lastsendtime = true;
				continue;
			}
			if (x == 'errormessage') {
				form.value.errormessage = row[x];
				disabledForm.value.errormessage = true;
				continue;
			}
		}
		if (row) {
			crossRow.value = row
		}
		if (table) {
			crossTable.value = table
		}
		if (tips) {
			crossTips.value = tips
		}
		if (statusColumnName) {
			crossColumnName.value = statusColumnName
		}
		if (statusColumnValue) {
			crossColumnValue.value = statusColumnValue
		}
		formVisible.value = true
	}

	context?.$http({
		url: `${context?.$toolUtil.storageGet('sessionTable')}/session`,
		method: 'get'
	}).then(res => {
		var json = res.data.data
	})
}
//初始化
//声明父级调用
defineExpose({
	init
})
//关闭
const closeClick = () => {
	formVisible.value = false
}
//富文本
const editorChange = (e, name) => {
	form.value[name] = e
}
//提交
const save = async () => {
	var table = crossTable.value
	var objcross = JSON.parse(JSON.stringify(crossRow.value))
	let crossUserId = ''
	let crossRefId = ''
	let crossOptNum = ''
	if (type.value == 'cross') {
		if (crossColumnName.value != '') {
			if (!crossColumnName.value.startsWith('[')) {
				for (let o in objcross) {
					if (o == crossColumnName.value) {
						objcross[o] = crossColumnValue.value
					}
				}
				//修改跨表数据
				changeCrossData(objcross)
			} else {
				crossUserId = user.value.id
				crossRefId = objcross['id']
				crossOptNum = crossColumnName.value.replace(/\[/, "").replace(/\]/, "")
			}
		}
	}
	formRef.value.validate((valid) => {
		if (valid) {
			if (crossUserId && crossRefId) {
				form.value.crossuserid = crossUserId
				form.value.crossrefid = crossRefId
				let params = {
					page: 1,
					limit: 1000,
					crossuserid: form.value.crossuserid,
					crossrefid: form.value.crossrefid,
				}
				context?.$http({
					url: `${tableName}/page`,
					method: 'get',
					params: params
				}).then(res => {
					if (res.data.data.total >= crossOptNum) {
						context?.$toolUtil.message(`${crossTips.value}`, 'error')
						return false
					} else {
						context?.$http({
							url: `${tableName}/${!form.value.id ? "save" : "update"}`,
							method: 'post',
							data: form.value
						}).then(async res => {
							emit('formModelChange')
							context?.$toolUtil.message(`操作成功`, 'success')
							formVisible.value = false
						})
					}
				})
			} else {
				context?.$http({
					url: `${tableName}/${!form.value.id ? "save" : "update"}`,
					method: 'post',
					data: form.value
				}).then(async (res) => {
					emit('formModelChange')
					context?.$toolUtil.message(`操作成功`, 'success')
					formVisible.value = false
				})
			}
		} else {
			context.$message.error('请完善信息')
		}
	})
}
//修改跨表数据
const changeCrossData = async (row) => {
	if (type.value == 'cross') {
		await context?.$http({
			url: `${crossTable.value}/update`,
			method: 'post',
			data: row
		}).then(res => { })
	}
}
</script>
<style lang="scss" scoped>
// 表单
.formModel_form {

	// form item
	:deep(.el-form-item) {

		//label
		.el-form-item__label {}

		// 内容盒子
		.el-form-item__content {

			// 输入框
			.list_inp {}

			//日期选择器
			.list_date {}
		}
	}
}

// 按钮盒子
.formModel_btn_box {
	.cancel_btn {}

	.cancel_btn:hover {}

	.confirm_btn {}

	.confirm_btn:hover {}
}
</style>
