const search = document.querySelector('#search');
const menu = document.querySelector('#menu');
const sidebar = document.querySelector('#sidebar');
const groups = document.querySelectorAll('.group');
const tabs = document.querySelectorAll('.tabs button');

function selectTab(tab) {
    for (const button of tabs) {
        button.setAttribute('aria-pressed', button === tab);
        document.getElementById(button.dataset.target).hidden = button !== tab;
    }
}
tabs.forEach(tab => tab.onclick = () => selectTab(tab));
selectTab(tabs[0]);

function showMenu(open) {
    menu.setAttribute('aria-expanded', open);
    sidebar.classList.toggle('open', open);
}
menu.onclick = () => showMenu(!sidebar.classList.contains('open'));

function filterExamples() {
    const query = search.value.trim().toLowerCase();
    let count = 0;
    for (const group of groups) {
        const heading = group.querySelector('h2').textContent;
        for (const item of group.querySelectorAll('article')) {
            const text = [heading, item.id, item.textContent].join(' ').toLowerCase();
            item.hidden = !text.includes(query);
            if (!item.hidden) count++;
        }
        group.hidden = !group.querySelector('article:not([hidden])');
    }
    for (const section of document.querySelectorAll("#intro > section")) {
        const matches = section.hasAttribute("data-guide") && section.textContent.toLowerCase().includes(query);
        section.hidden = !!query && !matches;
        if (query && matches) count++;
    }
    document.querySelector('#results').textContent = query
        ? count ? count + ' matching entries' : 'No matches. Try “date”, “sum” or “substring”.'
        : '';
}
search.oninput = () => {
    showMenu(false);
    filterExamples();
    window.scrollTo(0, 0);
};
document.addEventListener('keydown', event => {
    if (event.key === '/' && event.target !== search && !event.ctrlKey && !event.metaKey) {
        event.preventDefault();
        search.focus();
    }
    if (event.key === 'Escape') {
        showMenu(false);
        search.value = '';
        filterExamples();
        search.blur();
    }
});
document.addEventListener('click', event => {
    if (event.target.closest('a[href^="#"]')) {
        showMenu(false);
        search.value = '';
        filterExamples();
    }
});

for (const block of document.querySelectorAll('pre')) {
    const button = document.createElement('button');
    button.textContent = 'Copy';
    button.onclick = async () => {
        const code = block.querySelector('code');
        try {
            await navigator.clipboard.writeText(code.textContent);
            button.textContent = 'Copied';
        } catch {
            window.getSelection().selectAllChildren(code);
            button.textContent = 'Selected';
        }
        setTimeout(() => button.textContent = 'Copy', 1600);
    };
    block.prepend(button);
}

const links = [...sidebar.querySelectorAll('a[href^="#"]')];
function highlightSection() {
    const active = links.filter(link => {
        const section = document.querySelector(link.hash);
        return section.getClientRects().length && section.getBoundingClientRect().top <= 160;
    }).pop();
    for (const link of links) {
        if (link === active) link.setAttribute('aria-current', 'location');
        else link.removeAttribute('aria-current');
    }
}
window.addEventListener('scroll', highlightSection, {passive: true});
highlightSection();
