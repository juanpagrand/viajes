(function () {
    function initHeroAudio() {
        const container = document.getElementById('hero-audio-container');
        const video = document.getElementById('hero-bg-video');
        const toggleBtn = document.getElementById('hero-audio-toggle');
        const panel = document.getElementById('hero-audio-panel');
        const muteBtn = document.getElementById('hero-mute-btn');
        const iconWrap = document.getElementById('hero-audio-icon-wrap');
        const panelIconWrap = document.getElementById('hero-panel-icon-wrap');
        const slider = document.getElementById('hero-volume-slider');

        if (!container || !video || !toggleBtn || !panel || !muteBtn || !iconWrap || !panelIconWrap || !slider) {
            return;
        }

        const STORAGE_KEY = 'heroVideoVolume';
        const DEFAULT_VOLUME = 0.6;
        let isOpen = false;

        let lastNonZeroVolume = parseFloat(localStorage.getItem(STORAGE_KEY));
        if (Number.isNaN(lastNonZeroVolume) || lastNonZeroVolume <= 0 || lastNonZeroVolume > 1) {
            lastNonZeroVolume = DEFAULT_VOLUME;
        }

        video.volume = lastNonZeroVolume;
        slider.value = String(lastNonZeroVolume);

        function getIconName() {
            if (video.muted || video.volume === 0) {
                return 'volume-x';
            }
            return video.volume < 0.5 ? 'volume-1' : 'volume-2';
        }

        function getAudioLabelKey() {
            return (video.muted || video.volume === 0) ? 'audio-unmute' : 'audio-mute';
        }

        function updateAudioLabels() {
            const key = getAudioLabelKey();
            const lang = localStorage.getItem('preferred-language') || document.documentElement.lang || 'es';
            const fallback = key === 'audio-unmute' ? 'Activar sonido' : 'Silenciar';
            const text = (typeof translations !== 'undefined' && translations[lang] && translations[lang][key])
                ? translations[lang][key]
                : fallback;
            muteBtn.setAttribute('data-i18n-aria-label', key);
            muteBtn.setAttribute('data-i18n-title', key);
            muteBtn.setAttribute('aria-label', text);
            muteBtn.setAttribute('title', text);
            toggleBtn.setAttribute('data-i18n-aria-label', key);
            toggleBtn.setAttribute('data-i18n-title', key);
            toggleBtn.setAttribute('aria-label', text);
            toggleBtn.setAttribute('title', text);
        }

        function renderIcons() {
            const iconName = getIconName();
            iconWrap.innerHTML = `<i data-lucide="${iconName}" class="w-5 h-5"></i>`;
            panelIconWrap.innerHTML = `<i data-lucide="${iconName}" class="w-4 h-4"></i>`;
            updateAudioLabels();
            if (typeof lucide !== 'undefined' && typeof lucide.createIcons === 'function') {
                lucide.createIcons();
            }
        }

        function setPanelOpen(open) {
            isOpen = open;
            if (open) {
                panel.classList.remove('opacity-0', 'scale-95', 'pointer-events-none');
                panel.classList.add('opacity-100', 'scale-100', 'pointer-events-auto');
            } else {
                panel.classList.remove('opacity-100', 'scale-100', 'pointer-events-auto');
                panel.classList.add('opacity-0', 'scale-95', 'pointer-events-none');
            }
            toggleBtn.setAttribute('aria-expanded', String(open));
        }

        function toggleMute() {
            if (video.muted || video.volume === 0) {
                video.muted = false;
                if (video.volume === 0) {
                    video.volume = lastNonZeroVolume;
                }
                slider.value = String(video.volume);
                video.play().catch(function () {});
            } else {
                video.muted = true;
            }
            renderIcons();
        }

        toggleBtn.addEventListener('click', function (e) {
            e.stopPropagation();
            if (!isOpen) {
                if (video.muted || video.volume === 0) {
                    video.muted = false;
                    if (video.volume === 0) {
                        video.volume = lastNonZeroVolume;
                    }
                    slider.value = String(video.volume);
                    video.play().catch(function () {});
                    renderIcons();
                }
                setPanelOpen(true);
            } else {
                setPanelOpen(false);
            }
        });

        muteBtn.addEventListener('click', function (e) {
            e.stopPropagation();
            toggleMute();
        });

        slider.addEventListener('input', function () {
            const val = Math.min(1, Math.max(0, parseFloat(slider.value) || 0));
            video.volume = val;
            video.muted = (val === 0);
            if (val > 0) {
                lastNonZeroVolume = val;
                localStorage.setItem(STORAGE_KEY, String(val));
                video.play().catch(function () {});
            }
            renderIcons();
        });

        document.addEventListener('click', function (e) {
            if (isOpen && !container.contains(e.target)) {
                setPanelOpen(false);
            }
        });

        renderIcons();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initHeroAudio);
    } else {
        initHeroAudio();
    }
})();
