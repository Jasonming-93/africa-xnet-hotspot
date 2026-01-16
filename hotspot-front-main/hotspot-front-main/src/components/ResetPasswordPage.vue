<template>
    <div class="reset-password-page">
      <div class="reset-password-container">
        <h1>Password Changed</h1>
        <p>Your password has been changed successfully.</p>
        <button class="back-to-login-button" @click="goToLogin">
          Back to Login
        </button>
      </div>
    </div>
  </template>

  <script>
  export default {
    name: "ResetPassword",
    methods: {
      goToLogin() {
        this.$router.push("/login");
      },
    },
  };
  </script>

  <style scoped>
.reset-password-page {
  display: flex;
  justify-content: center;
  align-items: center;
  font-family: Arial, sans-serif;
  margin: 0;
  padding: 0;
  height: 100vh; /* Full viewport height */
  width: 100%;
  background: linear-gradient(to top, #213061, #ffaf41);
  overflow: hidden; /* Prevents scrolling */
}

.reset-password-container {
    text-align: center;
    padding: 2rem;
    margin-bottom: 50px;
  }

  /* Heading Styles */
  .reset-password-container h1 {
    font-size: 36px;
    color: #fff;
    margin-bottom: 6rem;
    font-weight: bold;
  }

  /* Paragraph Styles */
  .reset-password-container p {
    font-size: 20px;
    color: #fff;
    margin-bottom: 2rem;
  }

  /* Button Styles */
  .back-to-login-button {
  width: 50%;
  padding: 7px 10px;
  background-color: #fff;
  color: #000;
  font-size: 20px;
  font-weight: 400;
  border: none;
  border-radius: 24px;
  height: 50px;
  transition: background-color 0.3s ease;
  margin-top: 20px;
  }



  /* Responsive design using media queries */
  @media (max-width: 768px) {
    .reset-password-container h1 {
      margin-top: -200px;
    }

  }

  @media (max-width: 480px) {
    .reset-password-container h1 {
      margin-top: -70px;
    }
  }

  @media (min-width:1024px){
    .back-to-login-button{
      cursor: pointer;
    }
  }

  </style>
