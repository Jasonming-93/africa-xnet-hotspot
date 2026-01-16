import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
    // state:() => {
    //     return {
    //         token: "",
    //         productId:"",
    //         productTitle:"",
    //         productFee:"",
    //         phoneNumber:""
    //     };
    // },
    state: () => ({
        userInfo: {
            userName:"",
            inviteCode:"",
            point:0,
            phoneNumber:"",
            freeTrialCount:0,
            uniName:"",
            token:"",
            isRegister:0,
        },
        mac: "",
        ip: "",
        product: null
    }),

    getters: {
        getUserInfo() {
            return this.userInfo
        },
        getProduct() {
            return this.product
        },
        getMac() {
            return this.mac
        },
        getIp() {
            return this.ip
        },
    },
    actions: {
        setUserInfo(value) {
            this.userInfo = value
        },
        resetUserInfo() {
            this.userInfo= {
                userName:"",
                inviteCode:"",
                point:0,
                phoneNumber:"",
                freeTrialCount:0,
                uniName:"",
                token:"",
                isRegister:0,
            }
        },
        setProduct(value) {
            this.product = value
        },
        setMac(value) {
            this.mac = value
        },
        setIp(value) {
            this.ip = value
        },
    }

})
