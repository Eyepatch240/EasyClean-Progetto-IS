<template>
  <footer class="footer">
    <div class="footer-container">
      <div class="footer-section">
        <h3>Link Utili</h3>
        <nav class="footer-links">
          <router-link to="/" class="footer-link">Home</router-link>
          <router-link to="/aboutUs" class="footer-link">Chi Siamo</router-link>
          <router-link to="/login" class="footer-link">Login</router-link>
          <router-link to="/registrazione" class="footer-link">Registrazione</router-link>
        </nav>
      </div>
      <div class="footer-section">
        <h3>Informazioni</h3>
        <nav class="footer-links">
          <router-link to="/privacy" class="footer-link">Privacy Policy</router-link>
          <router-link to="/careers" class="footer-link">Lavora con Noi</router-link>
          <router-link to="/support" class="footer-link">Assistenza</router-link>
        </nav>
      </div>
      <div class="footer-section">
        <h3>Contatti</h3>
        <p>Email: info@example.com</p>
        <p>Tel: +39 123 456 7890</p>
      </div>
      <div class="footer-section">
        <h3>Social</h3>
        <div class="social-links">
          <a href="#" class="social-link">Facebook</a>
          <a href="#" class="social-link">Instagram</a>
          <a href="#" class="social-link">LinkedIn</a>
          <a href="#" class="social-link">AstroVerse</a>
        </div>
      </div>
    </div>
    <div class="footer-logo">
      <img src="@/assets/img/LogoBianco.png" alt="logo" />
    </div>
    <div class="footer-bottom">
      <p>&copy; 2025 PIS-EasyClean</p>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  background-color: var(--vt-c-blue);
  color: white;
  padding: 40px 0 20px;
  margin-top: auto;
  width: 100%;
  box-sizing: border-box;
}

.footer-container {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-section {
  flex: 1;
  min-width: 250px;
  margin: 20px;
}

.footer-section h3 {
  color: white;
  margin-bottom: 20px;
  font-size: 1.2rem;
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer-link, .social-link {
  color: white;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer-link:hover, .social-link:hover {
  color: #ddd;
}

.social-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer-logo{
  text-align: center;
  margin-top: 30px;
}

.footer-logo img {
  height: 20px;
  width: auto;
  padding: 0;
}

.footer-bottom {
  text-align: center;
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

@media (max-width: 768px) {
  .footer-container {
    flex-direction: column;
    align-items: center;
  }

  .footer-section {
    text-align: center;
    margin: 10px 0;
  }

  .social-links {
    align-items: center;
  }
}

</style>
<script setup lang="ts">
</script>