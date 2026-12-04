import tippy from 'tippy.js'

// tooltip init
tippy('[data-tippy-content]')

tippy('.tip-content', {
  content(reference) {
    const id = reference.getAttribute('data-template');
    const template = document.getElementById(id);
    return template.innerHTML;
  },
  allowHTML: true,
  trigger: 'click',
  theme: 'light-border',
  interactive: true,
});