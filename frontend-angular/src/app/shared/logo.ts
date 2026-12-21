import { Component, input } from '@angular/core';

/** Logo : une courbe de progression. */
@Component({
  selector: 'app-logo',
  template: `
<svg [attr.width]="taille()" [attr.height]="taille()" viewBox="0 0 40 40" aria-hidden="true">
  <rect x="2" y="2" width="36" height="36" rx="11" fill="#5b3fd1"/>
  <path d="M10 26 l6 -6 l5 4 l9 -10" fill="none" stroke="#c5e38a" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>
  <circle cx="30" cy="14" r="3" fill="#fff"/>
</svg>`,
})
export class Logo {
  taille = input(36);
}
