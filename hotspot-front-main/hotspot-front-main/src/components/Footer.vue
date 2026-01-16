<template>
    <footer class="footer-container">
      <div class="footer-content">
        <!-- Footer Text -->
        <p class="text">Phone Number</p>
        <p class="number">+ 254 791 012 345</p>

        <!-- Social Media Links -->

          <p class="email">Email:</p>
         <p class="sales">sales@etnet.co.ke</p>

      </div>
    </footer>
  </template>

  <script>
  export default {};
  </script>

  <style scoped>
  /* Full width footer styling */
  .footer-container {
    width: 100%;
    background-color: #fff;
    color: #000;
    padding: 20px 15px;
    position: relative; /* Adjust for relative positioning */
    bottom: 0;
    text-align: center; /* Center content */
    height: 100px;

    font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
    margin-top: -10px;
  }

  /* Footer content centering */
  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    font-weight: 800;
    margin-top: -18px;
  }

  /* Footer text */
  .text {
    margin-bottom: -10px;
    font-size: 1rem;
  }

  .number{
    margin-bottom: -8px;
    font-size:1.2rem;
  }

  .email{
    margin-bottom: -15px;
    font-size:1rem;
  }

  .sales{
    font-size:1.2rem;
  }

  /* Responsive styling */
  @media (max-width: 768px) {
    .footer-container {
      padding: 15px 10px;
    }

    .footer-text {
      font-size: 12px;
    }

    .social-icons {
      gap: 10px;
    }
  }
  </style>
