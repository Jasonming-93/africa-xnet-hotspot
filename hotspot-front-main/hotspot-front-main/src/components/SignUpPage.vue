<template>
  <div class="signup-page">

    <div :class="['signup-container', { 'blurred-background': toastMessage }]">
      <img src="@/assets/return.png" alt="Back" class="return-button" @click="goBack" @mousedown.prevent/>

      <h1>Sign Up</h1>

      <!-- Sign-up Form -->
      <form @submit.prevent="handleSignUp" class="signup-form">
        <div class="form-group">
          <label for="name">Name</label>
          <input id="name" type="text" v-model="userName" />
        </div>

        <div class="form-group">
          <label for="phone">Phone Number</label>
          <input id="phone" type="text" v-model="phoneNumber" />
        </div>

        <div class="form-group password-container">
          <label for="password">Password</label>
          <input
            id="password"
            :type="passwordVisible ? 'text' : 'password'"
            v-model="password"
          />
          <i
            class="eye-icon"
            :class="passwordVisible ? 'fa fa-eye-slash' : 'fa fa-eye'"
            @click="togglePasswordVisibility('password')"
          ></i>
        </div>

        <div class="form-group password-container">
          <label for="confirm-password">Confirm Password</label>
          <input
            id="confirm-password"
            :type="confirmPasswordVisible ? 'text' : 'password'"
            v-model="confirmPassword"
          />
          <i
            class="eye-icon"
            :class="confirmPasswordVisible ? 'fa fa-eye-slash' : 'fa fa-eye'"
            @click="togglePasswordVisibility('confirmPassword')"
          ></i>
        </div>

        <div class="form-group">
          <label for="referral-code">Referral Code (Optional)</label>
          <input id="referral-code" type="text" v-model="inviteCode" />
        </div>

        <div class="form-group otp-container">
          <label for="otp">OTP</label>
          <input id="otp" type="text" v-model="smsCode" />
          <button type="button" @click="sendOtp" :disabled="buttonDisabled" class="send-code-btn">
            {{ buttonDisabled ? `Resend in ${countdown}s` : 'Send Code' }}
          </button>
        </div>

        <button type="submit" class="submit-btn">Sign Up</button>
      </form>
      <p class="login">Already have an account?</p>
      <a class="login-link" @click="goToLogin">Log in</a>

    </div>

    <!-- Toast Component -->
    <Toast
      v-if="toastMessage"
      :message="toastMessage"
      :type="toastType"
      @close-toast="handleToastClose"
    />
  </div>
</template>

<script>
import axios from "axios";
import Toast from "./Toast.vue";
import { useUserStore } from "@/stores/user";
import { useCookies } from "vue3-cookies";
const { cookies } = useCookies();

export default {
  components: { Toast },
  data() {
    return {
      phoneNumber: "",
      userName: "",
      password: "",
      confirmPassword: "",
      smsCode: "",
      inviteCode: "",
      toastMessage: "",
      toastType: "info",
      buttonDisabled: false, // Controls the button state
      countdown: 60, // Starting value for the countdown
      timer: null, // Holds the timer reference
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
    goToLogin() {
        this.$router.push("/login");
      },
    goBack() {
      this.$router.push("/");
    },
    showToast(message, type = "info") {
      this.toastMessage = message;
      this.toastType = type;
    },
    handleToastClose() {
      if (this.toastMessage === "Sign-up successful!") {
        // Navigate to the landing page if the toast message is "Sign-up successful!"
        this.$router.push({ name: 'LandingPage' });
      }
      // Clear toast message to remove blur effect
      this.toastMessage = "";
    },
    async sendOtp() {
      const phoneRegex = /^(07|01)\d{8}$/;

      if (!phoneRegex.test(this.phoneNumber)) {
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
          { phoneNumber: this.phoneNumber }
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
    async handleSignUp() {
      const phoneRegex = /^(07|01)\d{8}$/;

      if (!this.userName) {
        this.showToast("Name is required!", "error");
        return;
      }
      if (!phoneRegex.test(this.phoneNumber)) {
        this.showToast("Please enter a valid Kenyan phone number!", "error");
        return;
      }
      if (!this.password) {
        this.showToast("Password is required!", "error");
        return;
      }
      if (!this.confirmPassword) {
        this.showToast("Confirm Password is required!", "error");
        return;
      }
      if (this.password !== this.confirmPassword) {
        this.showToast("Passwords do not match!", "error");
        return;
      }
      if (!this.smsCode) {
        this.showToast("OTP is required!", "error");
        return;
      }

      const payload = {
        userName: this.userName.trim(),
        password: this.password.trim(),
        confirmPassword: this.confirmPassword.trim(),
        phoneNumber: this.phoneNumber.trim(),
        smsCode: this.smsCode.trim(),
        inviteCode: this.inviteCode.trim(),
      };

      try {
        const response = await axios.post(
          import.meta.env.VITE_APP_API_URL + "/hotspot/register",
          payload
        );

        if (response.status === 200 && response.data.code === 0) {
          const userData = response.data.data;
          const userStore = useUserStore();
          userStore.setUserInfo(userData);
          
          cookies.set("et-uniName", userData.uniName, "100d");
          cookies.set("et-token", userData.token, "100d");
          // Show the success toast
          this.showToast("Sign-up successful!", "success");
        } else {
          this.showToast(response.data.message || "Failed to register.", "error");
        }
      } catch (error) {
        this.showToast("Error during sign-up!", "error");
      }
    },
  },
  beforeUnmountDestroy() {
    if (this.timer) {
      clearInterval(this.timer);
    }
  },
};
</script>



<style scoped>

.signup-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(to bottom, #213061, #ffaf41);
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
  width: 100%;
}

.signup-container {
  width: 90%;
  max-width: 400px;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  margin-top: 10px;
}

.return-button {
  width: 20px;
  height: auto;
  display: block;
  top: 20px;
  left: 20px;
}


.signup-container h1 {
  font-size: 25px;
  font-weight: bold;
  color: #fff;
  margin-bottom: 20px;
  margin-top: -30px;
}

.signup-form input {
  width: 90%;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 5px;
  font-size: 20px;;
  border-radius:24px;
  height: 30px;
}

/* Label styles */
label {
  font-size: 1.2rem;
  font-weight: bold;
  color: #fff;
  margin-top: 20px;
  display: block;
  text-align: left;
  margin-left: 20px;
}

.submit-btn {
  width: 50%;
  padding: 7px 10px;
  background-color: #fff;
  color: #000;
  font-size: 20px;
  font-weight: regular;
  border: none;
  border-radius: 24px;
  height: 50px;
  transition: background-color 0.3s ease;
  margin-top: 20px;
}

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

.send-code-btn {
  background-color: #fff;
  color: #000;
  font-size: 1rem;
  border: none;
  border-radius: 24px;
  width:8rem;
  height: 3.3rem;
  margin-left: -20px;

}

.login {
  margin-top: 10px;
  font-size: 20px;
  color: #000;
}

.login-link {
  display: block;
  color: #000;
  text-decoration: none;
  font-size: 20px;
  margin-top:-20px;
}

/* Blurred Background Styles */
.blurred-background {
  filter: blur(8px);
  pointer-events: none;
  opacity: 0.6;
  transition: filter 0.1s ease, opacity 0.1s ease;
}

@media (min-width: 480px){
.signup-container{
    margin-top: 20px;
  }

  .otp-container input {
  flex: 1;
  margin-left:-5px;
  width: 13rem;
}
}

@media (max-width: 480px){
  .signup-container{
    margin-top: -50px;
  }

  .otp-container input {
  flex: 1;
  margin-left:-5px;
  width: 11rem;
}
}

@media (max-width: 389px){
  .signup-container{
    margin-top: 10px;
  }

.otp-container input {
  flex: 1;
  margin-left:-4px;
  width: 9.5rem;
}
}
@media (width:390px){
  .otp-container input {
  flex: 1;
  margin-left:-4px;
  width: 10rem;
}
}

@media (max-width: 360px){
  .otp-container input {
  flex: 1;
  margin-left:-3px;
  width: 7.5rem;
}
}

@media (min-width:1024px){
  .return-button,
  .send-code-btn,
  .submit-btn,
  .login-link{
    cursor:pointer;
  }
}

</style>

