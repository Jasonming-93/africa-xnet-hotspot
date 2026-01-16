<template>
  <div class="login-page">

    <div class="login-container" :class="{ 'blurred': toastMessage }">
      <img src="@/assets/return.png" alt="Back" class="return-button" @click="goBack" @mousedown.prevent />
      <h1>Login</h1>
      <form @submit.prevent="handleLogin" class="login-form">
        <div class="input-group">
          <label for="phone">Phone Number</label>
          <input
            type="text"
            id="phone"
            v-model="phoneNumber"
            required
          />
        </div>

        <div class="input-group">
          <div class="label-forgot">
            <label for="password">Password</label>
            <button type="button" class="forgot-btn" @click="goToForgotPassword">Forgot?</button>
          </div>
          <div class="password-group">
            <input
              type="password"
              id="password"
              v-model="password"
              required
            />
          </div>
        </div>

        <button type="submit" class="login-btn">Login</button>
      </form>

      <p class="signup">
        Don’t have an account? </p><a class="signup-link" @click="goToSignUp">Sign Up </a>

    </div>

    <Toast v-if="toastMessage" :message="toastMessage" :type="toastType" />
  </div>
</template>


<script>
import Toast from "./Toast.vue";
import axios from "axios";
import { useUserStore } from "@/stores/user";
import { useCookies } from "vue3-cookies";
const { cookies } = useCookies();

export default {
  components: {
    Toast,
  },
  data() {
    return {
      phoneNumber: "",
      password: "",
      toastMessage: "",
      toastType: "info",
    };
  },
  methods: {
    // Navigate to the previous page
    goBack() {
      this.$router.go(-1);
    },
    goToSignUp(){
      this.$router.push("/signup");
    },
    // Navigate to Forgot Password page
    goToForgotPassword() {
      console.log("Forgot Password button clicked!");
      this.$router.push("/password");
    },

    // Handle user login
    async handleLogin() {
  console.log("Login initiated...");

  // Validate phone number format
  const phoneRegex = /^(07|01)\d{8}$/;
  if (!phoneRegex.test(this.phoneNumber)) {
    this.showToast("Please enter a valid phone number!", "error");
    return;
  }

  // Check if password is empty
  if (!this.password.trim()) {
    this.showToast("Password is required!", "error");
    return;
  }

  try {
    console.log("Sending login request...");


    const loginUrl = `${import.meta.env.VITE_APP_API_URL}/hotspot/login`;

    const response = await axios.post(loginUrl,
      {
        uniName: this.phoneNumber,
        password: this.password,
      },
      {
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
        },
        withCredentials: true, // Ensures cookies are sent for authentication
        maxRedirects: 5, // Follow redirects if any occur
      }
    );

    // Check for successful login response
    if (response.status === 200 && response.data.code === 0) {
      console.log("Login successful:", response.data);

      // Store user data in local storage
      const userStore = useUserStore();
      userStore.setUserInfo(response.data.data);

      // Set authentication cookies
      cookies.set("et-uniName", response.data.data.uniName, "100d");
      cookies.set("et-token", response.data.data.token, "100d");
      cookies.set("et-password", this.password, "100d");

      // Redirect to homepage
      this.$router.push("/");
    } else {
      this.showToast("Login failed! Please check your credentials.", "error");
    }

  } catch (error) {
    console.error("Login API Error:", error.response ? error.response.data : error.message);
    this.showToast("Login failed! Please try again.", "error");
  } finally {
    this.resetForm();
  }
},



    // Reset form fields
    resetForm() {
      this.phoneNumber = "";
      this.password = "";
    },

    // Display toast notifications
    showToast(message, type = "info") {
      console.log(`Toast Message: ${message}, Type: ${type}`);
      this.toastMessage = message;
      this.toastType = type;
      setTimeout(() => {
        this.toastMessage = "";
      }, 4000);
    },
  },

  created() {

  },
};
</script>


<style scoped>

.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(to bottom, #213061, #ffaf41);
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
  width: 100%;

}

.login-container {
  width: 90%;
  max-width: 400px;
  border-radius: 12px;
  padding: 20px;
  text-align: center;

}

.blurred-background {
  filter: blur(8px);
  pointer-events: none;
  opacity: 0.6;
  transition: filter 0.1s ease, opacity 0.1s ease;
}

.login-container h1 {
  font-size: 25px;
  color: #fff;
  margin-bottom: 15px;
  text-align: center;
  font-weight: bold;
}

.login-form {
  display: flex;
  flex-direction: column;
  margin-left: -20px;
  gap: 15px;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
}

.input-group {
  display: flex;
  flex-direction: column;
  text-align: left;
  margin-bottom: 15px;
  position: relative;
  z-index: 1000;
}

label {
  font-size: 23px;
  color: #fff;
  text-align: left;
  margin-top: 10px;
  margin-left: 25px;
}

.label-forgot {
  font-size: 23px;
  color: #fff;
  text-align: left;
  margin-bottom: 10px;
}

input {
  width: 90%;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 5px;
  font-size: 20px;;
  border-radius:24px;
  height: 30px;
  margin-left: 15px;
  position: relative;
  z-index: 1000;
}

.password-group {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: -10px;
  position: relative;
  z-index: 1000;
}

.forgot-btn {
  background: none;
  border: none;
  color: #000;
  font-size: 16px;
  cursor: pointer;
  font-weight: 700;
  margin-left: 150px;
}

.login-btn {
  position: relative; /* Change from fixed to relative */
  margin-top: 10px; /* Adjust margin to create space between inputs and button */
  left: 50%;
  transform: translateX(-50%);
  width: 50%;
  max-width: 200px;
  padding: 12px 0;
  background-color: #fff;
  color: #000;
  font-size: 20px;
  border: none;
  border-radius: 24px;
  height: 50px;
  transition: background-color 0.3s ease;
}

.signup {
  position: relative; /* Change from fixed to relative */
  margin-top: 10px; /* Adds spacing below the login button */
  font-size: 20px;
  font-weight: 400;
  color: black;
  display: flex;
  align-items: center;
  gap: 5px;
  white-space: nowrap;
  justify-content: center;
}

.signup-link {
  font-size: 20px;
  font-weight: 400;
  color: black;
  text-decoration: none;
  display: block;
  text-align: center;
  margin-top: -20px;
}



.return-button {
  position: absolute;
  width: 20px;
  height: auto;
  display: block;
  top: 30px;
  left: 30px;
  z-index: 10;
}
 @media (min-width: 460px){
.forgot-btn {
  margin-left: 220px;
}
.login-container{
margin-top: -100px;
}
  }

@media (max-width: 360px){
    .login-container{
margin-top: -200px;
}

.forgot-btn {
  margin-left: 130px;
}
}

@media (max-width: 459px){
    .login-container{
margin-top: -300px;
}

.forgot-btn {
  margin-left: 190px;
}
}
@media (max-width: 410px){
    .login-container{
margin-top: -250px;
}

.forgot-btn {
  margin-left: 160px;
}
}

@media (max-width: 389px){
  .login-container{
margin-top: -160px;
}

.forgot-btn {
  margin-left: 130px;
}
}

@media(min-width: 1024px) {
  .return-button,
  .forgot-btn,
  .login-btn,
  .signup-link {
 cursor: pointer;
}

}

</style>
