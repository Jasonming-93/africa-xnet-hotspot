<template>
  <div id="app" class="app-container">
    <!-- Show the loading spinner if isLoading is true -->
    <LoadingSpinner v-if="isLoading" />

    <main class="main-content">
      <router-view />
    </main>
    <Footer v-if="$route.meta.showFooter" />
  </div>
</template>

<script>
import Footer from './components/Footer.vue'

export default {
  components: {
    Footer
  },
  data() {
    return {
      isLoading: true, // Spinner will be shown by default, change based on app state
    }
  },
  created() {
    // Simulate loading (replace with actual data fetching/loading logic)
    setTimeout(() => {
      this.isLoading = false // Hide spinner after 3 seconds (or once data is loaded)
    }, 3000) // Example delay for loading
  },
  watch: {
    // Optionally, watch for route changes to control loading state (e.g., when navigating between pages)
    $route: function () {
      this.isLoading = true
      setTimeout(() => {
        this.isLoading = false
      }, 3000) // Adjust timing as needed
    },
  },
}
</script>

<style scoped>
/* App container setup */
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh; /* Ensures the container takes the full viewport height */
  margin: 0; /* Removes default margin */
  padding: 0; /* Removes default padding */

  width: 100%;
  overflow-x: hidden;
  overflow-y: hidden;
  left: 0;
}

/* Main content setup */
.main-content {
  flex-grow: 1; /* Ensures the main content fills the space between header and footer */
  display: flex; /* Allows flexible layout */
  justify-content: center; /* Centers content horizontally */
  align-items: center; /* Centers content vertically */
  width: 100%; /* Full width for the main content */
}
</style>
