<template>
  <div class="forgot-password-page">
    <div :class="['forgot-password-container', { 'blurred-background': toastMessage }]">
      <img src="@/assets/return.png" alt="return-button" class="return-button" @click="handleReturn" />
      <h1>Forgot Password?</h1>
      <p>Don't worry! It happens. Please enter the phone number associated with your account.</p>

      <div class="input-group">
        <label for="phone-number">Phone Number</label>
        <input type="text" id="identifier" v-model="identifier"/>
      </div>
      <div class="input-group">
        <label for="new-password">New Password</label>
        <input :type="passwordVisible ? 'text' : 'password'" id="new-password" v-model="newPassword" />
        <i class="eye-icon" :class="passwordVisible ? 'fa fa-eye-slash' : 'fa fa-eye'" @click="togglePasswordVisibility('passwordVisible')"></i>
      </div>
      <div class="input-group">
        <label for="confirm-password">Confirm Password</label>
        <input :type="confirmPasswordVisible ? 'text' : 'password'" id="confirm-password" v-model="confirmPassword" />
        <i class="eye-icon" :class="confirmPasswordVisible ? 'fa fa-eye-slash' : 'fa fa-eye'" @click="togglePasswordVisibility('confirmPasswordVisible')"></i>
      </div>
      <div class="input-group otp-container">
        <label for="otp">OTP</label>
        <input type="text" id="sms-code" v-model="smsCode" />
        <button class="send-code-button" type="button" @click="handleSendCode" :disabled="buttonDisabled">
          {{ buttonDisabled ? `Resend in ${countdown}s` : 'Send Code' }}
        </button>
      </div>
      <button class="reset-password-button" @click="handleResetPassword">Reset Password</button>
    </div>
    <Toast v-if="toastMessage" :message="toastMessage" :type="toastType" @close-toast="handleToastClose" />
  </div>
</template>

<script>
import axios from "axios";
import Toast from "./Toast.vue";
export default {
  components: { Toast },
  data() {
    return {
      identifier: "",
      smsCode: "",
      newPassword: "",
      confirmPassword: "",
      toastMessage: "",
      toastType: "info",
      buttonDisabled: false,
      countdown: 60,
      timer: null,
      passwordVisible: false,
      confirmPasswordVisible: false,
    };
  },
  watch: {
    countdown(newCountdown) {
      if (newCountdown <= 0) {
        clearInterval(this.timer);
        this.buttonDisabled = false;
      }
    },
  },
  methods: {
    showToast(message, type = "info") {
      this.toastMessage = message;
      this.toastType = type;
    },
    handleToastClose() {
      if (this.toastMessage === "Password reset successful!") {
        this.$router.push("/reset");
      }
      this.toastMessage = "";
    },
    togglePasswordVisibility(field) {
      this[field] = !this[field];
    },
    async handleSendCode() {
      const phoneRegex = /^(07|01)\d{8}$/;
      if (!phoneRegex.test(this.identifier)) {
        this.showToast("Please enter a valid Kenyan phone number!", "error");
        return;
      }

      this.buttonDisabled = true;
      this.countdown = 60;
      this.timer = setInterval(() => {
        if (this.countdown > 0) {
          this.countdown -= 1;
        } else {
          this.buttonDisabled = false;
          clearInterval(this.timer);
        }
      }, 1000);

      try {
        const response = await axios.post(
          import.meta.env.VITE_APP_API_URL + "/hotspot/sendSmsCode",
          { phoneNumber: this.identifier }
        );
        if (response.status === 200 && response.data.code === 0) {
          this.showToast("OTP sent successfully! Check your messages.", "success");
        } else {
          this.showToast(response.data.message || "Failed to send OTP.", "error");
        }
      } catch (error) {
        this.showToast("Network error. Please check your connection.", "error");
        this.buttonDisabled = false;
        clearInterval(this.timer);
      }
    },
    async handleResetPassword() {
      const phoneRegex = /^(07|01)\d{8}$/;
      if (!phoneRegex.test(this.identifier)) {
        this.showToast("Please enter a valid Kenyan phone number!", "error");
        return;
      }
      if (!this.newPassword.trim() || !this.confirmPassword.trim()) {
        this.showToast("Please fill in all password fields.", "error");
        return;
      }
      if (this.newPassword !== this.confirmPassword) {
        this.showToast("Passwords do not match!", "error");
        return;
      }
      if (!this.smsCode.trim()) {
        this.showToast("Please enter the OTP sent to your phone.", "error");
        return;
      }

      const payload = {
        uniName: this.identifier.trim(),
        smsCode: this.smsCode.trim(),
        newPassword: this.newPassword.trim(),
        confirmPassword: this.confirmPassword.trim(),
      };

      try {
        const response = await axios.post(
          import.meta.env.VITE_APP_API_URL + "/hotspot/forgetPassword",
          payload
        );

        if (response.status === 200 && response.data.code === 0) {
          this.showToast("Password reset successful!", "success");
        } else {
          this.showToast(response.data.message || "Failed to reset password.", "error");
        }
      } catch (error) {
        this.showToast("An error occurred while resetting your password. Please try again.", "error");
      }
    },
    handleReturn() {
      this.$router.push({ name: "LoginPage" });
    },
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer);
    }
  },
};
</script>



  <style scoped>
  .forgot-password-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(to bottom, #213061, #ffaf41);
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
  width: 100%;
}

.forgot-password-container {
  width: 90%;
  max-width: 400px;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  margin-top: 20px;
}

.blurred-background {
  filter: blur(5px);
}

.return-button {
  width: 20px; /* Set the width of the image */
  height: auto; /* Maintain aspect ratio */
  display: block; /* Ensures it doesn't overflow inline content */
  top: 20px;
  left: 20px;
}

h1 {
  font-size: 25px;
  color: #fff;
  margin-top: 5px;
}

p {
  font-size: 15px;
  color: #fff;
  margin-bottom: 20px;
}

.input-group {
  display: flex;
  flex-direction: column;
  text-align: left;
  margin-bottom: 15px;

}

.input-group label {
  font-size: 1.2rem;
  font-weight: bold;
  color: #fff;
  margin-top: 20px;
  display: block;
  text-align: left;
  margin-left: 20px;
}

.input-group input {
  width: 90%;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 5px;
  font-size: 20px;;
  border-radius:24px;
  height: 30px;

}


/* Password container */
.eye-icon {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  color: #555;
}

/* OTP Section */
.otp-container {
  display: block;
  align-items: center;
  justify-content: space-between;
}

.otp-container input {
  flex: 1;
  margin-right: 40px;
  width: 9.5rem;
}

.send-code-button {
  background-color: #fff;
  color: #000;
  font-size: 16px;
  border: none;
  border-radius: 24px;
  width:8rem;
  height: 3.3rem;
  margin-left: -20px;
}



.reset-password-button {
  width: 50%;
  padding: 7px 10px;
  background-color: #fff;
  color: #000;
  font-size: 16px;
  font-weight: regular;
  border: none;
  border-radius: 24px;
  height: 50px;
  transition: background-color 0.3s ease;
  margin-top: 20px;;
}



/* Responsive Design */
@media (min-width: 481px){


  .otp-container input {
  flex: 1;
  margin-left:-5px;
  width: 13rem;
}
}

@media (min-width: 430px){

  .otp-container input {
  flex: 1;
  margin-left:1px;
  width: 13rem;
}
}

@media (max-width: 429px){


  .otp-container input {
  flex: 1;
  margin-left:1px;
  width: 11.4rem;
}
}

@media (max-width: 389px){

.otp-container input {
  flex: 1;
  margin-left:1px;
  width: 9.2rem;
}

}
@media (width:390px){
  .otp-container input {
  flex: 1;
  margin-left:0px;
  width: 10.3rem;
}
}

@media (max-width: 360px){
.otp-container input {
  flex: 1;
  margin-left:2px;
  width: 8.1rem;
}
}

@media (min-width:1024px){
  .return-button,
  .send-code-button,
  .reset-password-button{
    cursor: pointer;
  }
}

  </style>
