/* HostControl - interações do front-end */
(function () {
    'use strict';

    function slugify(t) {
        return (t || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '')
                .toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-+|-+$/g, '');
    }

    /* ---------- Busca e filtro por status (tabelas e cards) ---------- */
    function textoDe(el) {
        var c = el.cloneNode(true);
        c.querySelectorAll('.actions').forEach(function (x) { x.remove(); });
        return c.textContent.toLowerCase();
    }

    document.querySelectorAll('[data-filter-input]').forEach(function (input) {
        var alvo = document.querySelector(input.dataset.filterInput);
        if (!alvo) return;
        var escopo = input.closest('.panel') || document.querySelector('main');
        var aviso = escopo.querySelector('.no-results');
        var chips = escopo.querySelectorAll('.chip');
        var statusAtivo = '';

        function aplicar() {
            var termo = input.value.trim().toLowerCase();
            var lista = alvo.querySelectorAll('tbody tr:not(.empty-row), .filter-item');
            var visiveis = 0;
            lista.forEach(function (el) {
                var mostra = textoDe(el).indexOf(termo) !== -1 &&
                             (!statusAtivo || el.dataset.status === statusAtivo);
                el.hidden = !mostra;
                if (mostra) visiveis++;
            });
            if (aviso) aviso.hidden = !(lista.length > 0 && visiveis === 0);
        }

        input.addEventListener('input', aplicar);
        chips.forEach(function (chip) {
            chip.addEventListener('click', function () {
                chips.forEach(function (c) { c.classList.remove('active'); c.setAttribute('aria-pressed', 'false'); });
                chip.classList.add('active');
                chip.setAttribute('aria-pressed', 'true');
                statusAtivo = chip.dataset.status || '';
                aplicar();
            });
        });
    });

    /* ---------- Janela de confirmação ---------- */
    var dialog = document.createElement('dialog');
    dialog.className = 'confirm-dialog';
    dialog.innerHTML =
        '<form method="dialog">' +
        '<h3>Confirmar ação</h3><p></p>' +
        '<div class="dialog-actions">' +
        '<button value="cancel" class="btn btn-outline">Voltar</button>' +
        '<button value="ok" class="btn btn-danger">Confirmar</button>' +
        '</div></form>';

    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form.matches || !form.matches('form[data-confirm]')) return;
        e.preventDefault();
        dialog.querySelector('p').textContent = form.dataset.confirm;
        dialog.returnValue = '';
        dialog.addEventListener('close', function () {
            if (dialog.returnValue === 'ok') form.submit();
        }, { once: true });
        dialog.showModal();
    });

    /* ---------- Máscaras ---------- */
    function mascaraCpf(v) {
        v = v.replace(/\D/g, '').slice(0, 11);
        return v.replace(/(\d{3})(\d)/, '$1.$2')
                .replace(/(\d{3})(\d)/, '$1.$2')
                .replace(/(\d{3})(\d{1,2})$/, '$1-$2');
    }
    function mascaraTelefone(v) {
        v = v.replace(/\D/g, '').slice(0, 11);
        if (v.length > 10) return v.replace(/(\d{2})(\d{5})(\d{4})/, '($1) $2-$3');
        if (v.length > 6)  return v.replace(/(\d{2})(\d{4})(\d{0,4})/, '($1) $2-$3');
        if (v.length > 2)  return v.replace(/(\d{2})(\d{0,5})/, '($1) $2');
        return v;
    }
    function aplicar(id, fn) {
        var el = document.getElementById(id);
        if (!el) return;
        el.value = fn(el.value);
        el.addEventListener('input', function () { el.value = fn(el.value); });
    }

    /* ---------- Foto do quarto (com alternativas) ---------- */
    function linkValido(url) {
        return typeof url === 'string' && /^https:\/\//i.test(url.trim());
    }

    function carregarFoto(el) {
        var base = el.dataset.base || '';
        var slug = slugify(el.dataset.tipo);
        var cfg = (window.FOTOS_POUSADA && window.FOTOS_POUSADA.quartos) || {};
        var lista = [];
        if (slug && linkValido(cfg[slug])) lista.push(cfg[slug]);
        if (slug) lista.push(base + slug + '.jpg');
        if (linkValido(cfg.padrao)) lista.push(cfg.padrao);
        lista.push(base + 'padrao.jpg');

        el.classList.remove('has-photo');
        el.style.backgroundImage = '';

        (function tentar(i) {
            if (i >= lista.length) return;          /* sem foto: fica o fundo padrão */
            var img = new Image();
            img.onload = function () {
                el.style.backgroundImage = 'url("' + img.src + '")';
                el.classList.add('has-photo');
            };
            img.onerror = function () { tentar(i + 1); };
            img.src = lista[i];
        })(0);
    }

    document.addEventListener('DOMContentLoaded', function () {
        document.body.appendChild(dialog);

        aplicar('cpf', mascaraCpf);
        aplicar('telefone', mascaraTelefone);

        /* Datas: ano com no máximo 4 dígitos */
        document.querySelectorAll('input[type="date"]').forEach(function (campo) {
            campo.addEventListener('input', function () {
                var m = /^(\d{4})\d+(-.*)$/.exec(campo.value);
                if (m) campo.value = m[1] + m[2];
            });
        });

        /* Data de saída nunca antes da entrada */
        var entrada = document.getElementById('dataEntrada');
        var saida = document.getElementById('dataSaida');
        if (entrada && saida) {
            var ajustar = function () { if (entrada.value) saida.min = entrada.value; };
            entrada.addEventListener('change', ajustar);
            ajustar();
        }

        /* Foto grande (hero): link do fotos-config.js, se houver */
        var hero = window.FOTOS_POUSADA && window.FOTOS_POUSADA.hero;
        if (linkValido(hero)) {
            var imgHero = new Image();
            imgHero.onload = function () {
                document.documentElement.style.setProperty('--hero-img', 'url("' + imgHero.src + '")');
            };
            imgHero.src = hero.trim();
        }

        /* Fotos dos quartos */
        document.querySelectorAll('.room-photo[data-base]').forEach(carregarFoto);

        /* Pré-visualização no cadastro de quarto */
        var tipo = document.getElementById('tipo');
        var previa = document.querySelector('.room-preview');
        if (tipo && previa) {
            tipo.addEventListener('change', function () {
                previa.dataset.tipo = tipo.value;
                carregarFoto(previa);
            });
        }

        /* Data de hoje no início */
        var hoje = document.getElementById('data-hoje');
        if (hoje) {
            var txt = new Date().toLocaleDateString('pt-BR',
                { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
            hoje.textContent = txt.charAt(0).toUpperCase() + txt.slice(1);
        }
    });
})();