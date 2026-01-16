<template>
  <div class="checkout-page">
    <!-- Blurred background when popup is active -->
    <div :class="{ 'blurred': isProcessing || isFailed || isSuccess || toastMessage}" class="full-page">
      <img src="@/assets/return.png" alt="Back" class="return-button" @click="goBack" />
      <header class="header">
        <h1 class="package-details">
          {{ userStore.product?.title || "Unknown Duration" }} at Ksh {{ userStore.product?.fee || 0 }}
        </h1>
      </header>

      <!-- Main Content -->
      <main class="main-content">
        <input v-model="phoneNumber" type="text" placeholder="Enter Phone Number" class="phone-input" />

        <div class="points-box" v-if="userStore.userInfo.isRegister">
          <p class="points-balance">Points Balance: {{ userStore.userInfo.point }}</p>
          <p class="points-info">10 points = 1 Ksh</p>
          <button @click="toggleUsePoints" :class="{ 'active': isUsePoint }">Use Points</button>
        </div>

        <button @click="handlePay" class="pay-btn">Pay Now</button>
      </main>
    </div>

    <div v-if="isProcessing" class="processing-popup">
      <div class="popup-content">
        <p class="popup-title">Pending</p>
        <img src="@/assets/time.png" alt="Processing" class="time-icon" />
        <p class="popup-message">Please wait while your payment is being processed</p>
      </div>
    </div>

    <div v-if="isFailed" class="failed-popup">
      <div class="error-card">
        <h2 class="title">Failed</h2>
        <img src="@/assets/failed.png" alt="Processing" class="failed-icon" />
        <p class="message">An unexpected error occurred while processing your payment.</p>
        <div class="button-container">
          <button class="tryagain-button" @click="handleTryAgain">Try Again</button>
        </div>
      </div>
    </div>

    <div v-if="isSuccess" class="success-popup">
      <div class="success-card">
        <h2 class="success-title">Success</h2>
        <img src="@/assets/success.png" alt="Processing" class="success-icon" />
        <p class="success-message">Your Payment was processed.</p>
        <div class="container-btn">
          <button class="gotit-button" @click="handleGotIt">Got It</button>
        </div>
      </div>
    </div>

    <!-- Toast Notification -->
    <Toast
      v-if="toastMessage"
      :message="toastMessage"
      :type="toastType"
      @close-toast="toastMessage = ''"
    />
  </div>
</template>

<script>
import { useUserStore } from "@/stores/user";
import axios from "axios";
import { useCookies } from "vue3-cookies";
import Toast from "@/components/Toast.vue";
const { cookies } = useCookies();

export default {
  components: { Toast },
  data() {
    return {
      phoneNumber: "",
      uniName: "",
      isUsePoint: false,
      isProcessing: false,
      isFailed: false,
      isSuccess: false,
      paymentId: null,
      toastMessage: "", // Holds toast message
      toastType: "", // Can be "info", "error", or "success"
    };
  },
  computed: {
    userStore() {
      return useUserStore();
    },
    isValidPhoneNumber() {
      return /^(07|01)\d{8}$/.test(this.phoneNumber);
    },
  },
  created() {
    const { cookies } = useCookies(); // Call inside lifecycle hooks
    if (cookies.isKey("et-uniName")) {
      this.uniName = cookies.get("et-uniName");
    }
  },
  methods: {
    showToast(message, type = "info") {
      this.toastMessage = message;
      this.toastType = type;
      setTimeout(() => {
        this.toastMessage = ""; // Hide toast after 3 seconds
      }, 3000);
    },

    toggleUsePoints() {
      if (!this.userStore.userInfo || this.userStore.userInfo.point < 10) {
        this.showToast("Insufficient points. Please use MPESA.", "error");
        return;
      }
      this.isUsePoint = !this.isUsePoint;
    },

    async handlePay() {
      console.log("handlePay started");
      var that = this;
      // if (!this.userStore.userInfo || (!this.isUsePoint && !this.isValidPhoneNumber)) {
      // 未注册用户，注册用户不使用积分，注册用户使用积分但积分不够
      if (!this.isValidPhoneNumber) {
        this.showToast("Please enter a valid Kenyan phone number!", "error");
        return;
      }

      this.isProcessing = true;
      this.isFailed = false;
      this.isSuccess = false;

      if (!this.uniName && cookies.isKey("et-uniName")) {
        this.uniName = cookies.get("et-uniName");
      }
      console.log("handle pay")
      console.log(that.userStore.mac)
      console.log(that.userStore.ip)
      const postParams = {
        uniName: that.uniName,
        phoneNumber: that.phoneNumber,
        productId: that.userStore.product.id,
        mac: that.userStore.mac,
        ip: that.userStore.ip,
        isUsePoint: that.isUsePoint ? 1 : 0,
      };
      console.log(postParams)
      try {
        const response = await axios.post(
          import.meta.env.VITE_APP_API_URL + "/hotspot/pay",
          postParams
        );

        console.log("Success:", response.data);
        cookies.set("et-uniName", response.data.data.uniName, "100d");
        that.uniName = response.data.data.uniName;
        that.paymentId = response.data.data.paymentId;

        if (response.data.data.mpesaCode == "0") {
          console.log("Checking pay status...");
          that.checkPayStatus();
        } else {
          that.isProcessing = false;
          that.isFailed = true;
        }
      } catch (error) {
        console.error("Error:", error);
        that.isProcessing = false;
        that.isFailed = true;
      }
    },
    checkPayStatus() {
      var that = this;
      this.intervalId = setInterval(async () => {
        try {
          const postParams = { paymentId: that.paymentId };
          console.log("Checking payment status:", postParams);

          const response = await fetch(import.meta.env.VITE_APP_API_URL + "/hotspot/payStatus", {
            method: "POST",
            body: JSON.stringify(postParams),
            headers: { "Content-Type": "application/json" },
          });

          const data = await response.json();
          console.log("Payment status response:", data);

          if (data.data.status == "3") {
            console.log("MPESA callback pending...");
          } else {
            clearInterval(that.intervalId);
            that.isProcessing = false;
            if (data.data.status == "1") {
              that.isFailed = true;
            } else {
              that.isSuccess = true;
            }
          }
        } catch (error) {
          clearInterval(that.intervalId);
          console.error("Error checking payment status:", error);
          that.isProcessing = false;
          that.isFailed = true;
        }
      }, 5000);
    },
    handleTryAgain() {
      this.isFailed = false;
    },

    handleGotIt() {
      this.isSuccess = false;
      this.$router.push("/");
    },

    goBack() {
      this.$router.go(-1);
    },
  },
};
</script>



<style scoped>

.overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4); /* Semi-transparent black */
  backdrop-filter: blur(10px); /* Blur effect */
  z-index: 10; /* Higher than the content but lower than the toast */
}
.checkout-page {
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
  width: 100%;
  background: linear-gradient(to bottom, #213061, #ffaf41);
  height: 100vh; /* Ensure the page takes the full viewport height */
  overflow: hidden; /* Prevent scrolling */
  position: relative; /* Maintain relative positioning for children */
}

.return-button {
    width: 20px; /* Further reduce size for very small screens */
    height: auto;
  }

.full-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;

  margin-bottom: 30px;
  margin-top: 30px;
  /* width: 100%; */
  /* border-radius: 10px; */
}

.blurred {
  filter: blur(5px);
}

.header {
  margin-top: 1.5rem;
  text-align: center;
  margin-top: 150px;

}

.return-button {
  width: 20px;
  /* Set the width of the image */
  height: auto;
  /* Maintain aspect ratio */
  /* Makes it look clickable */
  display: block;
  /* Ensures it doesn't overflow inline content */
  margin-top: 5px;
  margin-left: -330px;

}

.package-details {
  color: white;
  font-size: 30px;
  font-weight: bold;
  margin-top: -50px;

}

.main-content {
  margin-top: 6.5rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
}

.phone-input {
  background-color: white;
  border-radius: 1.5rem;
  padding: 0.75rem;
  width: 82%;
  text-align: center;
  margin-top:-50px;
  font-size: 20px;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
  outline: none;
  height: 2.8rem;
  border: none;
  font-weight: bold;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
}

.error-message {
  color: #000;
  font-size: 20px;
  margin-top: 0.25rem;
}

.points-box {
  background-color: white;
  /* padding: 1rem; */
  margin-top: 3rem;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
  text-align: center;
  width: 12.5rem;
  height: 8.4rem;
  font-weight: 600;
  border-radius: 24px;
}

.points-balance {
  color: black;
  font-size: 16px;
  margin-top: 0.7rem;
  width: 100%;
  font-weight: bold;
}

.points-info {
  color: black;
  font-size: 16px;
  margin-top: 0.25rem;
  font-weight: bold;
}

.points-box button {
  margin-top: 0.3rem;
  background-color: #989898;
  color: white;
  border-radius: 1.5rem;
  /* cursor: pointer; */
  width: 8.5rem;
  height: 2.1rem;
  font-weight: 600;
  border: none;
  font-size: 16px;
}

.points-box button.active {
  background-color: #222F63;
}

/* .use-points-btn:hover {
  background-color: #cbd5e0;
} */

.pay-btn {
  margin-top: 2.5rem;
  /* padding: 0.5rem 2rem; */
  background-color: #222F63;
  color: #fff;
  border-radius: 1.5rem;
  transition: background-color 0.3s;
  font-weight: bold;
  font-size: 16px;
  height: 3.5rem;
  width: 10.8rem;
  border: none;
}

.pay-btn:disabled {
  background-color: #455896;
  cursor: not-allowed;
}

.pay-btn:hover {
  background-color: #2b5287;
}

.processing-popup {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.popup-content {
  background-color: white;
  padding: 1.5rem;
  border-radius: 1rem;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
  text-align: center;
  width: 15rem;
}

.popup-title {
  color: #000;
  font-weight: bold;
  font-size: 24px;
}

.time-icon {
  width: 2.5rem;
  height: 2.5rem;
  margin-left: auto;
  margin-right: auto;
}

.popup-message {
  color: #000;
  font-size: 20px;
  margin-top: 0.75rem;
}

.failed-popup {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.error-card {
  background-color: white;
  padding: 1.5rem;
  border-radius: 1rem;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
  text-align: center;
  width: 15rem;
}

.failed-title {
  color: #000;
  font-weight: bold;
  font-size: 24px;
}

.failed-icon {

  width: 2.5rem;
  height: 2.5rem;
  margin-left: auto;
  margin-right: auto;
}

.failed-message {
  color: #000;
  font-size: 20px;
  margin-top: 0.75rem;
}

.tryagain-button {
  margin-top: 1rem;
  background-color: #000;
  color: white;
  border-radius: 1.5rem;
  width: 10rem;
  height: 3rem;
  font-weight: bold;
  border: none;
  font-size: 16px;

}


.success-popup {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.success-card {
  background-color: white;
  padding: 1.5rem;
  border-radius: 1rem;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
  text-align: center;
  width: 15rem;
}

.success-title {
  color: #000;
  font-weight: bold;
  font-size: 24px;
}

.success-icon {

  width: 2.5rem;
  height: 2.5rem;
  margin-left: auto;
  margin-right: auto;
}

.success-message {
  color: #000;
  font-size: 20px;
  margin-top: 0.75rem;
}

.gotit-button {
  margin-top: 1rem;
  background-color: #000;
  color: white;
  border-radius: 1.5rem;
  width: 10rem;
  height: 3rem;
  font-weight: bold;
  border: none;
  font-size: 16px;
}


@media (max-width: 380px) {
  .return-button {
    width: 20px;
    /* Set the width of the image */
    height: auto;
    /* Maintain aspect ratio */
    cursor: pointer;
    /* Makes it look clickable */
    display: block;
    /* Ensures it doesn't overflow inline content */
    margin-top: 5px;
    margin-left: -290px;
  }

  .package-details{
    margin-top: -100px;
  }

  .phone-input{
    margin-top: -90px;
  }

  @media (min-width: 1024px){
    .return-button,
    .points-box button,
    .pay-btn,
    .tryagain-button,
    .gotit-button{
      cursor: pointer;
    }
  }

}
</style>
