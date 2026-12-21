// ===== TheRuki — Personal Site =====
(() => {
  const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ---------- Typing animation ----------
  const typingEl = document.getElementById("typing-text");
  const phrases = [
    "توسعه‌دهنده‌ی وب",
    "میزبانی و شبکه",
    "ابزارهای هوش مصنوعی",
    "همیشه در حال یادگیری",
  ];

  if (typingEl && !prefersReduced) {
    let phraseIndex = 0;
    let charIndex = 0;
    let deleting = false;

    const tick = () => {
      const current = phrases[phraseIndex];

      if (!deleting) {
        if (charIndex < current.length) {
          charIndex += 1;
          typingEl.textContent = current.slice(0, charIndex);
          window.setTimeout(tick, 92 + Math.random() * 70);
        } else {
          window.setTimeout(() => {
            deleting = true;
            tick();
          }, 1700);
        }
      } else {
        if (charIndex > 0) {
          charIndex -= 1;
          typingEl.textContent = current.slice(0, charIndex);
          window.setTimeout(tick, 45);
        } else {
          deleting = false;
          phraseIndex = (phraseIndex + 1) % phrases.length;
          window.setTimeout(tick, 380);
        }
      }
    };

    window.setTimeout(tick, 700);
  } else if (typingEl) {
    typingEl.textContent = phrases[0];
  }

  // ---------- Scroll reveal ----------
  const revealEls = Array.from(document.querySelectorAll(".reveal"));

  if ("IntersectionObserver" in window && !prefersReduced) {
    const io = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) return;
          entry.target.classList.add("is-visible");
          io.unobserve(entry.target);
        });
      },
      { threshold: 0.1, rootMargin: "0px 0px -40px 0px" }
    );

    let stagger = 0;
    revealEls.forEach((el) => {
      el.style.setProperty("--reveal-delay", `${(stagger % 4) * 90}ms`);
      stagger += 1;
      io.observe(el);
    });
  } else {
    revealEls.forEach((el) => el.classList.add("is-visible"));
  }

  // ---------- Sticky nav shadow + active section ----------
  const nav = document.getElementById("nav");
  const navLinks = Array.from(document.querySelectorAll(".nav-link"));
  const sections = ["home", "about", "projects", "tools", "contact"]
    .map((id) => document.getElementById(id))
    .filter(Boolean);

  const setActive = (id) => {
    navLinks.forEach((link) => link.classList.toggle("active", link.dataset.nav === id));
  };

  const onScroll = () => {
    if (nav) nav.classList.toggle("scrolled", window.scrollY > 24);
  };
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  if ("IntersectionObserver" in window) {
    const sectionObserver = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) setActive(entry.target.id);
        });
      },
      { rootMargin: "-30% 0px -55% 0px", threshold: 0 }
    );
    sections.forEach((s) => sectionObserver.observe(s));
  }
})();
