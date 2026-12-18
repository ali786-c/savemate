/* ==========================================================================
   SaveMate Interactive Javascript
   Includes: Theme Switching, Mobile Menu, FAQ Accordion, Simulator Logic
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    
    /* ── 1. Theme Manager ────────────────────────────────────────────────── */
    const themeToggleBtn = document.getElementById('theme-toggle');
    const bodyElement = document.body;
    
    // Check saved theme or user preference
    const savedTheme = localStorage.getItem('savemate-theme');
    if (savedTheme) {
        bodyElement.className = savedTheme;
    } else {
        // Default to dark theme
        bodyElement.className = 'dark-theme';
    }
    
    if (themeToggleBtn) {
        themeToggleBtn.addEventListener('click', () => {
            if (bodyElement.classList.contains('dark-theme')) {
                bodyElement.classList.remove('dark-theme');
                bodyElement.classList.add('light-theme');
                localStorage.setItem('savemate-theme', 'light-theme');
            } else {
                bodyElement.classList.remove('light-theme');
                bodyElement.classList.add('dark-theme');
                localStorage.setItem('savemate-theme', 'dark-theme');
            }
        });
    }

    /* ── 2. Mobile Responsive Menu ───────────────────────────────────────── */
    const menuToggleBtn = document.getElementById('menu-toggle');
    const mobileMenuPanel = document.getElementById('mobile-menu');
    
    if (menuToggleBtn && mobileMenuPanel) {
        menuToggleBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            menuToggleBtn.classList.toggle('menu-active');
            mobileMenuPanel.classList.toggle('menu-open');
        });
        
        // Close menu when clicking navigation links
        const mobileLinks = mobileMenuPanel.querySelectorAll('.mobile-link, .btn-download-mobile');
        mobileLinks.forEach(link => {
            link.addEventListener('click', () => {
                menuToggleBtn.classList.remove('menu-active');
                mobileMenuPanel.classList.remove('menu-open');
            });
        });

        // Close menu when clicking outside header
        document.addEventListener('click', (e) => {
            if (!menuToggleBtn.contains(e.target) && !mobileMenuPanel.contains(e.target)) {
                menuToggleBtn.classList.remove('menu-active');
                mobileMenuPanel.classList.remove('menu-open');
            }
        });
    }

    /* ── 3. FAQ Accordion ────────────────────────────────────────────────── */
    const faqTriggers = document.querySelectorAll('.faq-trigger');
    
    faqTriggers.forEach(trigger => {
        trigger.addEventListener('click', () => {
            const faqItem = trigger.parentElement;
            const isOpen = faqItem.classList.contains('faq-active');
            
            // Close all other FAQs first
            document.querySelectorAll('.faq-item').forEach(item => {
                item.classList.remove('faq-active');
                item.querySelector('.faq-trigger').setAttribute('aria-expanded', 'false');
            });
            
            // Toggle current FAQ
            if (!isOpen) {
                faqItem.classList.add('faq-active');
                trigger.setAttribute('aria-expanded', 'true');
            }
        });
    });


});
