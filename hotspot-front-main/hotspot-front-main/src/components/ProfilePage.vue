<template>
  <div class="personal-center">
    <div class="top-half">
    <img src="@/assets/return.png" alt="Back" class="return-button" @click="goBack" />

    <div class="header">
       <div class="profile">
        <img src="@/assets/user.png" alt="User" class="profile-icon" />

      </div>
      <h2>{{ userStore.userInfo.userName }}</h2>
    </div>
    </div>

    <div class="bottom-half">

        <div class="points">
          <img src="@/assets/point.png" alt="Point" class="point-icon" />
          <span class="point-data">My Points: {{ userStore.userInfo.point }}</span>

        </div>
       <div class="invite">
        <img src="@/assets/invite.png" alt="Invite" class="invite-icon" />
        <p class="invite-data">Invitation code</p>
      </div>

      <div class="copy">
        <p class="invite-code">{{ userStore.userInfo.inviteCode }}</p>
        <img src="@/assets/copy.png" alt="Copy" class="copy-icon" @click="copyInviteCode" />
      </div>


      <div class="logout" @click="logout">
        <img src="@/assets/logout.png" alt="Logout" class="logout-icon" />
        <span class="logout-text">Log out</span>
      </div>
    </div>
  </div>


  <div v-if="toastMessage" class="overlay"></div>


  <Toast
    v-if="toastMessage"
    :message="toastMessage"
    :type="toastType"
    @close-toast="closeToast"
  />
</template>

<script>
import { useUserStore } from "@/stores/user";
import { useCookies } from "vue3-cookies";
import Toast from "@/components/Toast.vue";

const { cookies } = useCookies();

export default {
  components: { Toast },
  data() {
    return {
      toastMessage: "",
      toastType: "",
    };
  },
  computed: {
    userStore() {
      return useUserStore();
    },
  },
  created() {
    const etToken = cookies.get("et-token");
    var that = this;
    if (etToken) {
      let postParams = { token: etToken };
      fetch(import.meta.env.VITE_APP_API_URL + "/hotspot/refreshUserInfo", {
        method: "POST",
        body: JSON.stringify(postParams),
        headers: { "Content-Type": "application/json" },
      })
        .then((response) => response.json())
        .then((data) => {
          if (data.code === 0) {
            const userStore = useUserStore();
            cookies.set("et-uniName", data.data.uniName, "100d");
            cookies.set("et-token", data.data.token, "100d");
            userStore.setUserInfo(data.data);
          }
        })
        .catch((error) => console.log(error));
    }
  },
  methods: {
    showToast(message, type = "info") {
      this.toastMessage = message;
      this.toastType = type;
    },

    closeToast() {
      this.toastMessage = "";
    },

    copyInviteCode() {
      navigator.clipboard.writeText(this.userStore.userInfo.inviteCode);
      this.showToast("Invitation code copied!", "success");
    },

    logout() {
      cookies.remove("et-uniName");
      cookies.remove("et-token");
      const userStore = useUserStore();
      userStore.resetUserInfo();
      this.$router.push({ path: "/" });
    },

    goBack() {
      this.$router.go(-1);
    },
  },
};
</script>


<style scoped>
/* Blur Overlay */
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
/* Base Styles for Personal Center */
.personal-center {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  box-sizing: border-box;
  background: linear-gradient(135deg, #ff9900, #ffcc00); /* Apply gradient to full background */
  overflow: hidden; /* Ensures no overflow issues */
  position: relative;
}
.top-half {
  width: 100%;
  height: 50vh;
  background: transparent; /* No background needed since .personal-center has gradient */
}
.bottom-half {
  width: 100%;
  height: 50vh;
  background: white;
  border-radius: 24px 24px 0px 0px; /* Rounded top corners */
  position: absolute;
  bottom: 0;
  left: 0;
}
/* Header Section */
.header {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-top: 100px;
}
.return-button {
  position: absolute; /* Position it relative to the parent container */
  top: 60px; /* Adjust the vertical position */
  left: 20px; /* Adjust the horizontal position */
  width: 20px; /* Set the width of the image */
  height: auto; /* Maintain aspect ratio */
  cursor: pointer; /* Makes it look clickable */
}
.profile-icon {
  width: 103px;
  height: 102px;
}
h2 {
  font-size: 48px;
  color: #000;
  font-weight: 700;
  align-items: center;
  justify-content: center;
  display: flex;
  margin-top: -10px;
}
/* Points Section */
.points {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px; /* Space between icon and text */
  margin-top: 50px;
  margin-left: 0px;
  white-space: nowrap; /* Prevents text from wrapping */
}

.point-icon {
  width: 46px;
  height: 45px;
  flex-shrink: 0; /* Prevents the icon from shrinking */
}

.point-data {
  font-size: 24px;
  font-weight: 700;
  color: #000;
  min-width: 180px; /* Set a fixed minimum width */
  text-align: left; /* Ensures text alignment */
  white-space: nowrap; /* Prevents line breaks */
  overflow: hidden; /* Ensures long text doesn't overflow */
  text-overflow: ellipsis; /* Adds '...' if text overflows */
}


/* Invite Section */
.invite {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px; /* Space between icon and text */
  margin-top: 10px; /* Space above logout section */
  margin-left: -5px;
}
.invite-icon {
  width: 45px;
}
.invite-data {
  font-size: 24px;
  font-weight: 700;
  color: #000;
  margin-left: 15px;

}
.invite-code-section {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  gap: 10px; /* Space between the code and copy icon */
  margin-top: 0px;
}
.invite-code {
  font-size: 24px;
  font-weight: 700;
  color: #000;
  margin-left: 160px;
}
.copy{
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%; /* Stretch horizontally */
  gap: 10px; /* Space between icon and text */
  margin-top: -30px;
  margin-left:-66px;
}
.copy-icon {
  width: 40px;
  height: 40px;
}

.logout {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%; /* Stretch horizontally */
  gap: 35px; /* Space between icon and text */
  margin-left: -40px;
}
.logout-icon {
  width: 32px;
  height: 40px;
}
.logout-text {
  font-size: 24px;
  font-weight: bold;
  color: red;
}

@media(min-width:1024px){
  .return-button,
  .logout-text{
    cursor: pointer;
  }
}
</style>

