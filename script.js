// ===== TheRuki — Personal Site =====
(() => {
  const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ---------- Scroll reveal ----------
  const revealEls = Array.from(document.querySelectorAll(".reveal"));

  if ("IntersectionObserver" in window && !prefersReduced) {
    let stagger = 0;
    const io = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) return;
          entry.target.classList.add("is-visible");
          io.unobserve(entry.target);
        });
      },
      { threshold: 0.08, rootMargin: "0px 0px -36px 0px" }
    );
    revealEls.forEach((el) => {
      el.style.setProperty("--reveal-delay", `${(stagger % 5) * 70}ms`);
      stagger += 1;
      io.observe(el);
    });
  } else {
    revealEls.forEach((el) => el.classList.add("is-visible"));
  }

  // ---------- Sticky nav ----------
  const nav = document.getElementById("topnav");

  const onScroll = () => {
    if (nav) nav.classList.toggle("scrolled", window.scrollY > 10);
  };
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  // ---------- Active section ----------
  const navLinks = Array.from(document.querySelectorAll(".nav-links a"));
  const sections = ["about", "projects", "tools", "contact"]
    .map((id) => document.getElementById(id))
    .filter(Boolean);

  const setActive = (id) => {
    navLinks.forEach((link) => link.classList.toggle("active", link.dataset.nav === id));
  };

  if ("IntersectionObserver" in window) {
    const sectionObserver = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) setActive(entry.target.id);
        });
      },
      { rootMargin: "-35% 0px -50% 0px", threshold: 0 }
    );
    sections.forEach((s) => sectionObserver.observe(s));
  }

  // ---------- Smooth hash links + tiny delay for header ----------
  navLinks.forEach((link) => {
    link.addEventListener("click", () => setActive(link.dataset.nav));
  });
})();
