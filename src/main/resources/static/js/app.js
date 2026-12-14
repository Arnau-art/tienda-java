/* ==========================================================================
   TIENDA FUTURISTA — Lógica de cliente
   Tema oscuro/claro, menú móvil, modales, carrito (fetch a la API REST)
   ========================================================================== */
(function () {
    'use strict';

    /* ---------- Token CSRF para peticiones fetch ---------- */
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content || '';

    function fetchJson(url, options = {}) {
        const opts = Object.assign({}, options, {
            headers: Object.assign(
                { 'X-CSRF-TOKEN': csrfToken },
                options.body ? { 'Content-Type': 'application/json' } : {},
                options.headers || {}
            )
        });
        return fetch(url, opts).then(response => {
            if (!response.ok) throw new Error('Error HTTP: ' + response.status);
            return response.json();
        });
    }

    /* ---------- Tema oscuro / claro ---------- */
    const Theme = {
        KEY: 'tienda-theme',
        apply(theme) {
            document.documentElement.setAttribute('data-theme', theme);
        },
        init() {
            document.querySelectorAll('.theme-toggle').forEach(btn => {
                btn.addEventListener('click', () => {
                    const current = document.documentElement.getAttribute('data-theme') === 'light' ? 'light' : 'dark';
                    const next = current === 'dark' ? 'light' : 'dark';
                    this.apply(next);
                    localStorage.setItem(this.KEY, next);
                });
            });
        }
    };
    Theme.init();

    /* ---------- Menú móvil ---------- */
    const navToggle = document.querySelector('.nav-toggle');
    const navLinks = document.querySelector('.nav-links');
    if (navToggle && navLinks) {
        navToggle.addEventListener('click', () => {
            navToggle.classList.toggle('open');
            navLinks.classList.toggle('open');
        });
    }

    /* ---------- Toast ---------- */
    function toast(message, type) {
        let container = document.querySelector('.toast-container');
        if (!container) {
            container = document.createElement('div');
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        const el = document.createElement('div');
        el.className = 'toast' + (type ? ' ' + type : '');
        el.textContent = message;
        container.appendChild(el);
        setTimeout(() => el.remove(), 3500);
    }

    /* ---------- Modales genéricos ---------- */
    function openModal(id) {
        const overlay = document.getElementById(id);
        if (overlay) overlay.classList.add('show');
    }
    function closeModal(id) {
        const overlay = document.getElementById(id);
        if (overlay) overlay.classList.remove('show');
    }
    document.querySelectorAll('.modal-overlay').forEach(overlay => {
        overlay.addEventListener('click', e => {
            if (e.target === overlay) overlay.classList.remove('show');
        });
    });
    document.querySelectorAll('[data-close-modal]').forEach(btn => {
        btn.addEventListener('click', () => closeModal(btn.getAttribute('data-close-modal')));
    });
    document.addEventListener('keydown', e => {
        if (e.key === 'Escape') document.querySelectorAll('.modal-overlay.show').forEach(m => m.classList.remove('show'));
    });

    /* ---------- Resolución de imágenes (uploads primero, /img como fallback) ---------- */
    function setImg(img, photo) {
        if (!img) return;
        img.onerror = function () { img.onerror = null; img.src = '/img/' + photo; };
        img.src = '/uploads/img/' + photo;
    }

    /* ---------- Contador del carrito ---------- */
    function updateCartBadge(totalItems) {
        document.querySelectorAll('.cart-count').forEach(badge => {
            badge.textContent = totalItems;
            badge.style.display = totalItems > 0 ? 'grid' : 'none';
        });
    }

    /* ---------- Ficha de producto (modal, usa /api/productos/{id}) ---------- */
    document.querySelectorAll('a.open-info-product').forEach(link => {
        link.addEventListener('click', event => {
            event.preventDefault();
            const id = link.getAttribute('data-id');
            const modal = document.getElementById('infoProduct');
            fetchJson('/api/productos/' + id)
                .then(data => {
                    modal.querySelector('#productName').textContent = data.name;
                    modal.querySelector('#productPrice').textContent = data.price + ' €';
                    setImg(modal.querySelector('#productImage'), data.photo);
                    const addBtn = modal.querySelector('#modalAddToCart');
                    if (addBtn) addBtn.setAttribute('data-id', data.id);
                    openModal('infoProduct');
                })
                .catch(() => toast('No se pudo cargar el producto', 'error'));
        });
    });

    /* ---------- Añadir al carrito (POST /cart/add) ---------- */
    function addToCart(id) {
        const formData = new URLSearchParams();
        formData.append('id', id);
        return fetch('/cart/add', {
            method: 'POST',
            headers: { 'X-CSRF-TOKEN': csrfToken, 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData.toString()
        }).then(response => {
            if (!response.ok) throw new Error('Error HTTP: ' + response.status);
            return response.json();
        });
    }

    document.querySelectorAll('a.add-to-cart').forEach(link => {
        link.addEventListener('click', event => {
            event.preventDefault();
            const id = link.getAttribute('data-id');
            addToCart(id)
                .then(data => {
                    updateCartBadge(data.totalItems);
                    // Modal "Producto añadido al carrito" (equivalente al _cartModal original)
                    const modal = document.getElementById('cart-modal');
                    if (modal) {
                        modal.querySelector('.name').textContent = data.name;
                        setImg(modal.querySelector('img'), data.photo);
                        modal.querySelector('#quantity').value = data.quantity;
                        const updateBtn = modal.querySelector('.update');
                        if (updateBtn) updateBtn.setAttribute('data-id', data.id);
                    }
                    openModal('cart-modal');
                })
                .catch(() => toast('No se pudo añadir el producto', 'error'));
        });
    });

    // Añadir desde el modal de ficha
    const modalAddBtn = document.getElementById('modalAddToCart');
    if (modalAddBtn) {
        modalAddBtn.addEventListener('click', () => {
            const id = modalAddBtn.getAttribute('data-id');
            if (!id) return;
            addToCart(id)
                .then(data => {
                    updateCartBadge(data.totalItems);
                    closeModal('infoProduct');
                    const modal = document.getElementById('cart-modal');
                    if (modal) {
                        modal.querySelector('.name').textContent = data.name;
                        setImg(modal.querySelector('img'), data.photo);
                        modal.querySelector('#quantity').value = data.quantity;
                        modal.querySelector('.update').setAttribute('data-id', data.id);
                    }
                    openModal('cart-modal');
                })
                .catch(() => toast('No se pudo añadir el producto', 'error'));
        });
    }

    /* ---------- Actualizar cantidad desde el modal ---------- */
    const modalUpdateBtn = document.querySelector('#cart-modal .update');
    if (modalUpdateBtn) {
        modalUpdateBtn.addEventListener('click', () => {
            const id = modalUpdateBtn.getAttribute('data-id');
            const quantity = parseInt(document.querySelector('#cart-modal #quantity').value, 10) || 1;
            fetchJson('/cart/update', {
                method: 'PATCH',
                body: JSON.stringify({ id: id, quantity: quantity })
            })
                .then(data => {
                    updateCartBadge(data.totalItems);
                    toast('Cantidad actualizada', 'success');
                })
                .catch(() => toast('No se pudo actualizar', 'error'));
        });
    }

    /* ---------- Página del carrito ---------- */
    document.querySelectorAll('a.remove-item').forEach(link => {
        link.addEventListener('click', event => {
            event.preventDefault();
            const id = link.getAttribute('data-id');
            fetchJson('/cart/delete', {
                method: 'DELETE',
                body: JSON.stringify({ id: id, quantity: 0 })
            })
                .then(data => {
                    updateCartBadge(data.totalItems);
                    const item = document.getElementById('item-' + id);
                    if (item) item.remove();
                    const totalEl = document.getElementById('totalCart');
                    if (totalEl) totalEl.textContent = data.totalCart.toFixed(2).replace('.', ',') + ' €';
                    const rows = document.querySelectorAll('.cart-item');
                    if (rows.length === 0) location.reload();
                    toast('Producto eliminado del carrito', 'success');
                })
                .catch(() => toast('No se pudo eliminar', 'error'));
        });
    });

    document.querySelectorAll('.qty-update').forEach(btn => {
        btn.addEventListener('click', () => {
            const id = btn.getAttribute('data-id');
            const input = document.querySelector('.qty-input[data-id="' + id + '"]');
            const quantity = parseInt(input.value, 10) || 0;
            fetchJson('/cart/update', {
                method: 'PATCH',
                body: JSON.stringify({ id: id, quantity: quantity })
            })
                .then(() => location.reload())
                .catch(() => toast('No se pudo actualizar', 'error'));
        });
    });

    // Botón checkout: la pasarela de pago no existe en el proyecto original
    const checkoutBtn = document.querySelector('[data-checkout]');
    if (checkoutBtn) {
        checkoutBtn.addEventListener('click', event => {
            event.preventDefault();
            toast('La pasarela de pago no está implementada en el proyecto original');
        });
    }

    /* ---------- Volver arriba ---------- */
    const backToTop = document.querySelector('.back-to-top');
    if (backToTop) {
        window.addEventListener('scroll', () => {
            backToTop.classList.toggle('visible', window.scrollY > 300);
        });
        backToTop.addEventListener('click', () => window.scrollTo({ top: 0, behavior: 'smooth' }));
    }
})();
