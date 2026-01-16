<template>
  <header class="header-container">
    <div class="header-content">
      <!-- Logo -->
      <img src="@/assets/logo.png" alt="ET NET" class="logo" />

      <div v-if="userStore.userInfo.isRegister" class="account-icon" @click="$router.push('/profile')">
        <img src="@/assets/user-home.png" alt="Account" />
      </div>
      <div v-else class="auth-links">
        <router-link to="/login" class="signup-link">Login</router-link> /
        <router-link to="/signup" class="signup-link">Sign Up</router-link>
      </div>
    </div>
<!-- Bundle Expiry Section -->
<div class="bundle-wrapper">
  <div v-for="(bundle, index) in bundles" :key="index" class="bundle-card">
    <div class="bundle-info">
      <div class="bundle-title">{{ bundle.productTitle }}</div>
      <div class="bundle-expire">Expiry: {{ bundle.expireAt }}</div>
    </div>
    <button
      v-if="bundle.productTitle !== 'No Active Bundles'" @click="reconnect(bundle)" class="reconnect-button">Reconnect
    </button>
  </div>
</div>
  </header>

  <div class="landing-page">
    <!-- Main Content -->
    <main class="main-container">
      <!-- Title Section -->
      <section class="title-section">
      <h1 :style="{ marginTop: titleTopValue + 'px' }">Explore</h1>
        <p>Reliable internet access for work, play, and everything in between.</p>
      </section>
      <section class="packages-section">
        <div v-for="(productItem, index) in products" :key="index">
          <div v-if="productItem.title == 'Test'">
            <div v-if="userStore.userInfo.uniName == '0798789709'">
              <div class="package-card">
                <div class="package-info">
                  <h2>{{ productItem.title }}</h2>
                  <div class="package-row">
                    <p class="points-text">
                      {{ productItem.isFree
                        ? "Enjoy " + productItem.description + " of lightning-fast internet for free. Sign up now to get started!"
                      : productItem.fee + " Ksh (" + (productItem.fee * 10) + " points)" }}
                    </p>
                    <button :class="productItem.isFree ? 'free-trial-button' : 'get-button'"
                      :disabled="productItem.isFree && userStore.userInfo.isRegister && userStore.userInfo.freeTrialCount < 1"
                      @click="handlePackageClick(productItem)">
                      {{ productItem.isFree ? "Free Trial" : "Get" }}
                    </button>
                  </div>

                  <p v-if="!productItem.isFree" class="earn-points">
                    Earn {{ productItem.point }} points from this purchase.
                  </p>
                </div>
              </div>
            </div>
          </div>
          <div v-else>
            <div class="package-card">
              <div class="package-info">
                <h2>{{ productItem.title }}</h2>
                <div class="package-row">
                  <p class="points-text">
                    {{ productItem.isFree
                      ? "Enjoy " + productItem.description + " of lightning-fast internet for free. Sign up now to get started!"
                    : productItem.fee + " Ksh (" + (productItem.fee * 10) + " points)" }}
                  </p>
                  <button :class="productItem.isFree ? 'free-trial-button' : 'get-button'"
                    :disabled="productItem.isFree && userStore.userInfo.isRegister && userStore.userInfo.freeTrialCount < 1"
                    @click="handlePackageClick(productItem)">
                    {{ productItem.isFree ? "Free Trial" : "Get" }}
                  </button>
                </div>

                <p v-if="!productItem.isFree" class="earn-points">
                  Earn {{ productItem.point }} points from this purchase.
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Info Section -->
      <section class="info-section">
        <div class="info-container">
          <div class="info-content">
            <div class="info-item" v-for="(info, index) in additionalInfo" :key="index">
              <h3>{{ info.title }}</h3>
              <p>{{ info.content }}</p>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- Popup Dialog -->
    <div v-if="showPopup" class="popup-overlay">
      <div class="popup-box"
        :class="{ 'popup-free-trial': selectedProduct?.isFree, 'popup-continue': !selectedProduct?.isFree }">
        <h3>{{ popupTitle }}</h3>
        <p>{{ popupMessage }}</p>
        <div class="popup-actions">
          <button v-for="action in popupActions" :key="action.label" class="popup-button" @click="action.handler">
            {{ action.label }}
          </button>
        </div>
      </div>
    </div>
  </div>

  <Toast v-if="toastMessage" :message="toastMessage" :type="toastType" @close-toast="closeToast" />
</template>

<script>
import { useUserStore } from "@/stores/user";
import axios from "axios";
import { useCookies } from "vue3-cookies";
const { cookies } = useCookies();
import Toast from "@/components/Toast.vue";


export default {
  components: { Toast },
  data() {
    return {
      packages: [],
      products: [],
      additionalInfo: [
        {
          title: "Stay Connected and Earn Rewards!",
          content:
            "Get 50% of your purchase amount back in points. The more you spend, the more you save!",
        },
        {
          title: "Invite Friends, Score Big:",
          content:
            "Share the joy! Earn 100 points for every friend you invite. Invite more, earn more!",
        },
        {
          title: "Registration Reward:",
          content:
            "Redeem your points effortlessly: 10 points = 1 shilling. Start saving now!",
        },
        {
          title: "Easy Redemption: ",
          content:
            "Our hotspot ensures seamless internet access while helping you save on future purchases through our reward points system. Stay connected, invite friends, and enjoy the perks of our loyalty program!",
        },
        {
          title: "Stay Connected Anywhere:",
          content:
            "Make sure you're in our wireless network coverage area to enjoy uninterrupted internet access.",
        },
      ],
      showPopup: false,
      popupTitle: "",
      popupMessage: "",
      popupActions: [],
      selectedProduct: null,
      toastMessage: "",
      toastType: "",
      titleTopValue:70
    };
  },
  computed: {
    userStore() {
      return useUserStore();
    },
  // titleMarginStyle() {
  //   console.log("titleMarginStyle")
  //   if (!this.userIsLoggedIn) {
  //     return {
  //       marginTop: '70px',
  //     };
  //   }

  //   const bundleCount = this.bundles.length;
  //   const estimatedOffset = 80 + bundleCount * 110;
  //   console.log(estimatedOffset)
  //   return {
  //     marginTop: `${estimatedOffset}px`,
  //   };
  // },
},
  created() {
    const userStore = useUserStore();
    this.fetchPackages();
    const urlParams = new URLSearchParams(window.location.search);
    console.log(urlParams.get('mac'));
    console.log(urlParams.get('ip'));
    if (urlParams.get('mac')) {
      console.log("set mac");
      userStore.setMac(urlParams.get('mac'));
    }
    if (urlParams.get('ip')) {
      console.log("set ip");
      userStore.setIp(urlParams.get('ip'));
    }

    const etToken = cookies.get("et-token");
    if (etToken) {
      let postParams = {
        token: etToken
      };
      var that = this;
      fetch(import.meta.env.VITE_APP_API_URL + "/hotspot/refreshUserInfo", {
        method: 'POST',
        body: JSON.stringify(postParams),
        headers: {
          'Content-Type': 'application/json'
        },
      })
        .then(response => response.json())
        .then(data => {
          console.log('POST Data:', data)
          if (0 == data.code) {
            that.bundles = data.data.subInfoList.map((bundle) => ({
              productTitle: bundle.productTitle,
              expireAt: bundle.expireAt ? new Date(bundle.expireAt).toLocaleString() : null, //format date to year,month,day, time
              subscriptionId: bundle.subscriptionId,
            }));
            cookies.set("et-uniName", data.data.uniName, "100d");
            cookies.set("et-token", data.data.token, "100d");
            userStore.setUserInfo(data.data);
            const bundleCount = that.bundles.length;
            if (bundleCount > 0){
              that.titleTopValue = 70 + bundleCount * 62;
            }else{
              that.titleTopValue = 70;
            }
          }
        })
        .catch(error => {
          console.log(error);
        })
    }

  },
  mounted() {
    this.checkIfUserIsLoggedIn();
  },

  methods: {
    showToast(message, type = "info") {
      this.toastMessage = message;
      this.toastType = type;
    },

    closeToast() {
      this.toastMessage = "";
    },
    async fetchPackages() {
      const response = await axios.get(
        import.meta.env.VITE_APP_API_URL + "/hotspot/productList"
      );
      this.products = response.data.data;
    },

checkIfUserIsLoggedIn() {
    const uniName = cookies.get("et-uniName");
    this.userIsLoggedIn = uniName !== undefined && uniName !== null;
  },
  async reconnect(bundle) {
    const uniName = cookies.get("et-uniName");
    var that = this;
    console.log(bundle)

    try {
      const response = await axios.post(
        `${import.meta.env.VITE_APP_API_URL}/hotspot/connect`,
        {
          mac: that.userStore.mac,
          ip: that.userStore.ip,
          uniName: uniName,
          subscriptionId:bundle.subscriptionId,
        },
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      console.log("Reconnect API Response:", response.data);

      if (response.data.code === 0) {
        this.showToast("Reconnection successful!", "success");
      } else {
        this.showToast("Reconnection failed: " + response.data.message, "error");
      }
    } catch (error) {
      console.error("Reconnect API Error:", error);
      this.showToast("Failed to reconnect. Please try again.", "error");
    }
  },
    handlePackageClick(productItem) {
      console.log(this.userStore)
      this.selectedProduct = productItem;
      var that = this;
      if (null != this.userStore.userInfo && this.userStore.userInfo.isRegister) {
        if (productItem.isFree) {
          if (this.userStore.userInfo.freeTrialCount < 1) {
            // free trial is finished
            this.showToast("Your free trial is finished!", "error");
          } else {
            console.log("test")
            console.log(that.userStore)
            let postParams = {
              uniName: cookies.get("et-uniName"),
              productId: that.selectedProduct.id,
              mac: that.userStore.mac,
              ip: that.userStore.ip
            };
            fetch(import.meta.env.VITE_APP_API_URL + "/hotspot/freeTrial", {
              method: 'POST',
              body: JSON.stringify(postParams),
              headers: {
                'Content-Type': 'application/json'
              },
            })
              .then(response => response.json())
              .then(data => {
                console.log('POST Data:', data)
                if (0 == data.code) {
                  that.userStore.userInfo.freeTrialCount = data.data;
                  that.showToast("Enjoy your internet!", "success");
                } else {
                  that.showToast(data.message, "error");
                }
              })
              .catch(error => {
                console.log(error);
                that.showToast("Please try again!", "error");
              })
          }
        } else {
          this.handleContinue();
        }
      } else {
        if (productItem.isFree) {
          this.popupTitle = "Free Trial Selected";
          this.popupMessage = "You need to sign up to proceed with the free trial.";
          this.popupActions = [
            { label: "Okay", handler: this.handleSignUp },
            { label: "Cancel", handler: this.closePopup },
          ];
        } else {
          this.popupTitle = "Continue without signing up?";
          this.popupMessage = "You'll earn points only if you sign up.";
          this.popupActions = [
            { label: "Continue", handler: this.handleContinue },
            { label: "Sign Up", handler: this.handleSignUp },
          ];
        }
        this.showPopup = true;
      }
    },
    handleSignUp() {
      this.showPopup = false;
      this.$router.push("/signup");
    },
    handleContinue() {
      this.showPopup = false;
      const userStore = useUserStore();
      userStore.setProduct(this.selectedProduct);
      this.$router.push("/checkout");
    },
    closePopup() {
      this.showPopup = false;
    },
  },
};
</script>


<style scoped>
/* General Styling */
.landing-page {
display: flex;
flex-direction: column;
min-height: 100vh;
max-width: 1200px;
background: #fff;
margin: 0 auto;
padding: 20px;
width: 100%;
/* Center horizontally */
font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
}

/* Title Section Styling */
.title-section {
text-align: left;
/* Move title to the left */
margin-bottom: 20px;

}

.title-section h1 {
font-size: 40px;
color: #000;
font-weight: bold;
margin-bottom: 10px;
/* margin-top: 200px; */

}

.title-section p {
font-size: 20px;
color: #213061;
font-weight: bold;
/* Add font weight */
margin-top: -5px;
}

/* Packages Section Styling */
.packages-section {
display: grid;
grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
grid-template-columns: repeat(3, 1fr);
  /* Show 3 cards in a row */
  gap: 50px;
  /* Increase spacing */
}

.package-card {
background: #fff;
border-radius: 24px;
box-shadow: 0 6px 15px rgba(0, 0, 0, 0.2);
overflow: visible;
transition: transform 0.3s ease, box-shadow 0.3s ease;
display: flex;
flex-direction: column;
padding: 5px;
height: 98%;
}

.package-card:hover {
transform: translateY(-5px);
box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15);
}

.package-info {
padding: 15px;
}

.package-info h2 {
font-size: 36px;
color: #000;
font-weight: bold;
margin-top: 1px;
}

.package-row {
display: flex;
align-items: center;
justify-content: space-between;
width: 100%;
}

.points-text {
font-size: 16px;
color: #000;
font-weight: bold;
margin-top: -5px;
flex: 1;
}

.package-actions {
display: flex;
justify-content: center;
margin-top: 15px;
}

/* Paid Package Button */
.get-button {
background-color: #ff901d;
color: #fff;
border: none;
padding: 10px 34px;
border-radius: 24px;
font-size: 15px;
transition: background-color 0.3s ease;
white-space: nowrap;
margin-bottom: -170px;
width: 43%;
margin-top: -45px;
}

/* Free Trial Button (Separate Styling) */
.free-trial-button {
background-color: #ff901d;
/* Same color for now, can be changed */
color: #fff;
border: none;
padding: 10px 21px;
border-radius: 24px;
font-size: 15px;
transition: background-color 0.3s ease;
white-space: nowrap;
margin-bottom: -90px;
margin-top: -40px;
width: 43%;
}


button:disabled {
background-color: #989898;
color: #fff;
cursor: not-allowed;
}

.earn-points {
font-size: 16px;
color: #000;
font-weight: bold;
margin-top: 5px;
width: 60%;
}


.popup-overlay {
position: fixed;
top: 0;
left: 0;
width: 100%;
height: 100%;
background: rgba(0, 0, 0, 0.5);
display: flex;
justify-content: center;
align-items: center;
z-index: 9999;
}

.popup-box {
background: #fff;
padding: 16px;
border-radius: 24px;
width: 300px;
height: 175px;
box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
text-align: center;
font-family: Arial, sans-serif;
}

.popup-box h3 {
font-size: 24px;
font-weight: bold;
margin-top: 4px;
}

.popup-box p {
font-size: 20px;
color: #000;
margin-bottom: 20px;
font-weight: medium;
margin-top: -10px;
}

.popup-actions {
display: flex;
border-top: 1px solid #BEBEBE;
margin: 0;
/* Ensure no spacing around buttons */
}

.popup-actions button {
flex: 1;
padding: 12px 0;
border: none;
background: none;
font-size: 20px;
font-weight: medium;
}

.popup-actions button:first-child {
border-right: 1px solid #BEBEBE;
}

.popup-free-trial {
background: #fff;
height: 150px;
}


.popup-continue {
background: #fff;
}

.info-section {
max-width: 1000px;
margin: 40px auto;
padding: 30px;
display: flex;
justify-content: center;
align-items: center;
margin-top: 40px;
border-radius: 24px;
box-shadow: 0 6px 15px rgba(0, 0, 0, 0.2);
/* Adjusted shadow for more visibility */
}

/* Info Card Styling */
.info-card {
background: #ffffff;
/* White card */
max-width: 800px;
/* Limit max width for readability */
width: 100%;
/* Responsive */
padding: 20px;
display: flex;
flex-direction: column;
gap: 16px;
/* Spacing between items */
border-radius: 24px;
}

/* Info Title */
.info-title {
font-size: 28px;
font-weight: bolder;
color: #333333;
margin-bottom: 8px;
}

/* Info Content */
.info-content {
font-size: 20px;
color: black;
/* line-height: 1.5; */
}
.info-content h3 {
font-size: 1.5rem;
font-weight: 600;
}

.info-content p {
font-size: 1.25rem;
}

.header-container {
width: 100%;
/* Full width of the screen */
background-color: #fff;
/* White background */

padding: 20px 40px;
margin-left: -15px;
/* Space around content */
position: fixed;
/* Keeps header at the top */
top: 0;
left: 0;
z-index: 1000;
/* Ensures header is above other elements */
height: 60px;
margin-bottom: 20px;
font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
}

/* Center content in the header */
.header-content {
max-width:1200px;
/* Maximum width for content */
margin: 0 auto;
/* Centers content horizontally */
display: flex;
justify-content: space-between;
/* Logo on left, link on right */
align-items: center;
/* Vertically center items */
margin-top: -10px;
}

/* Logo styling */
.logo {
height: px;
/* Keeps logo size consistent */
width: 150px;
/* Maintains aspect ratio */
margin-left: -35px;
}

.account-icon img {
width: 40px;
height: 40px;
object-fit: cover;
}
a {
color: #000;
text-decoration: none;
}

.auth-links {
margin-right: 30px;
}

/* Sign up link styling */
.signup-link {
color: black;
/* Blue color for the link */
font-weight: regular;
text-decoration: none;
/* Removes underline */
transition: color 0.3s ease;
/* Smooth transition on hover */
font-size: 1.2rem;
}

.bundle-wrapper {
display: flex;
flex-direction: column;
gap: 1rem;
margin-left: 50px;
width: 90%;
}

.bundle-card {
display: flex;
justify-content: space-between;
align-items: center;
background: #fff;
padding: 6px 10px;
border-radius: 8px;
font-size: 14px;
color: #333;
font-weight: 500;

box-shadow: inset 2px 2px 4px rgba(0, 0, 0, 0.2),
            inset -2px -2px 4px rgba(255, 255, 255, 0.7);

}

.bundle-info {
display: flex;
flex-direction: column;
}

.bundle-title {
font-weight: bold;
font-size: 14px;
color: #000;
margin-bottom: 1px;
}

.bundle-expire {
font-size: 13px;
color: #666;
}

.reconnect-button {
color: #000;
font-weight: bolder;
font-size: 15x;
border: none;
background: none;
}

@media (max-width: 768px) {
/* Adjust packages layout to show 1 card per row */
.packages-section {
  grid-template-columns: 1fr;
  gap: 20px;
}

/* Ensure package cards are centered */
.package-card {
  width: 98%;
  margin: 0 auto;
  justify-content: space-between;
  display: flex;
  flex-direction: column;
}

.package-row {
display: flex;
align-items: center;
justify-content: space-between;
width: 100%;
}

/* Adjust font sizes for readability */
.title-section h1 {
  font-size: 32px;
}

.title-section p {
  font-size: 18px;
}

.package-info h2 {
  font-size: 28px;
}

.package-info{
  margin-top: auto;
}

/* Fix buttons at the bottom */
.package-actions {
  position: sticky;
  bottom: 10px;
  display: flex;
  justify-content: center;
  background: white;
  padding: 10px 0;
  border-radius: 24px;
  width: 100%;
  margin-top: auto;
}

.get-button,
.free-trial-button {
  width: 35%;
  margin: 5px;
  display: flex;
  justify-content: center; /* Center text horizontally */
  align-items: center; /* Center text vertically */
  text-align: center;
  font-size: 17px;
}

/* Adjust button spacing */
.free-trial-button {
  padding: 10px 24px;
  position: relative;
}

.get-button {
  padding: 10px 30px;
  white-space: nowrap;
  margin-bottom:-65px;
}

/* Header adjustments */
.header-container {
  padding: 10px 10px;
}

 .header-content {
  flex-direction: row;
  justify-content: space-between;
}

/* Adjust logo */
.logo {
  width: 125px;
  margin-left: 15px;
}

.signup-link {
  font-size: 1rem;
}

.auth-links{
  margin-right: 10px;
}

.bundle-wrapper {
  width: 92%; /* Adjust width to fit smaller screens */
  margin-left: 3.2%;
  padding: 5px 8px;
  font-size: 14px;
}

.reconnect-button {
  padding: 5px 10px;
  font-size: 14px;
}

}

@media (min-width: 769px) and (max-width: 1000px){
/* Adjust button spacing */
.free-trial-button {
  padding: 10px 2px;
  position: relative;

}

.get-button {
  padding: 10px 3px;
  white-space: nowrap;
  margin-bottom:-200px;
}

.earn-points {
margin-top: 5px;
width: 55%;
}

.account-icon{
margin-right: 50px;
}

.bundle-wrapper {
  width: 94%;
  margin-left:-10px;
  font-size: 14px;
}

.reconnect-button {
  padding: 5px 14px;
  font-size: 13px;
}

}

@media (min-width: 1001px) and (max-width: 1140px){
.earn-points {
margin-top: 10px;
width: 40%;
}

.account-icon{
margin-right: 50px;
}

.popup-actions button,
.get-button,
.free-trial-button,
.reconnect-button{
cursor: pointer;
}

.bundle-wrapper {
  width: 95%;
  font-size: 15px;
  margin-left: -10px;
}

.reconnect-button {
  padding: 5px 16px;
  font-size: 14px;
}
}

@media (min-width: 1141px)and (max-width: 1345px){
.account-icon{
margin-right: 50px;
}
.popup-actions button,
.get-button,
.free-trial-button,
.reconnect-button {
  cursor: pointer;
}

.bundle-wrapper {
  width: 95%;
  font-size: 15px;
  margin-left: -5px;
}

.reconnect-button {
  padding: 5px 16px;
  font-size: 14px;
}

}

@media (min-width: 1346px){
.popup-actions button,
.get-button,
.free-trial-button,
.reconnect-button {
  cursor: pointer;
}



}
</style>

