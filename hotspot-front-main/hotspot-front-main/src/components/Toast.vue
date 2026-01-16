<template>
  <div v-if="show" class="toast-overlay">
    <div class="toast-container" :class="toastType">
      <p class="toast-title">{{ toastTitle }}</p>
      <p class="toast-message">{{ message }}</p>
      <button class="toast-button" @click="closeToast">OK</button>
    </div>
  </div>
</template>

<script>
export default {
  name: "CustomToast",
  props: {
    message: {
      type: String,
      required: true,
    },
    type: {
      type: String,
      default: "info", // Can be "info", "success", or "error"
    },
  },
  data() {
    return {
      show: true,
    };
  },
  computed: {
    toastType() {
      return `toast-${this.type}`;
    },
    toastTitle() {
      switch (this.type) {
        case "success":
          return "Success";
        case "error":
          return "Error";
        default:
          return "Info";
      }
    },
  },
  methods: {
    closeToast() {
      this.show = false; // Close the toast
      this.$emit("close-toast"); // Notify parent to remove blur
    },
  },
};
</script>

<style scoped>
/* Toast Container Styles */
.toast-container {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 250px;
  max-width: 90%;
  padding: 20px;
  background-color: #fff;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.2);
  border-radius: 24px;
  text-align: center;
  z-index: 1000; /* Ensure it appears on top of the blur */
  animation: popIn 5s ease-out; /* Apply the pop-in animation */

}

/* Blurred Background Styles */
.blurred-background {
  filter: blur(8px);
  pointer-events: none; /* Prevent interactions with blurred content */
  opacity: 0.6; /* Add a slight transparency */
  transition: filter 0.1s ease, opacity 0.1s ease; /* Smooth transition for blur effect */
}

/* Toast Title Styles */
.toast-title {
  font-size: 25px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #000;
}

/* Toast Message Styles */
.toast-message-success{
  font-size: 20px;
  margin-bottom: 20px;
  font-weight: 600;
  color: #000;
}

.toast-error {
  font-size: 20px;
  margin-bottom: 20px;
  font-weight: 600;
  color: #000;
}
.toast-info {
  font-size: 20px;
  margin-bottom: 20px;
  font-weight: 600;
  color: #000;
}

/* Toast Button Styles */
.toast-button {
  background: none;
  border: none;
  font-size: 20px;
  padding: 5px 10px;
  border-top: 2px solid #BEBEBE;
  width: 100%;
  outline: none;
  margin-top: 5px;
}

/* Animation for Toast Entrance */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translate(-50%, -60%);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%);
  }
}

@media (min-width:1024px){
  .toast-button{
cursor: pointer;
  }
}
</style>


