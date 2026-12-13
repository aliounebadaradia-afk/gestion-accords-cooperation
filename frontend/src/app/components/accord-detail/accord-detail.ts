import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpHeaders } from '@angular/common/http';
import { ActivitesPanel } from '../activites-panel/activites-panel';
import { ComitesPanel } from '../comites-panel/comites-panel';
import { DocumentsPanel } from '../documents-panel/documents-panel';

@Component({
  selector: 'app-accord-detail',
  standalone: true,
  imports: [CommonModule, ActivitesPanel, ComitesPanel, DocumentsPanel],
  templateUrl: './accord-detail.html'
})
export class AccordDetail implements OnChanges {
  @Input() accord: any;
  @Input() api = 'http://localhost:8081/api';
  @Input() headers!: HttpHeaders;
  @Input() accords: any[] = [];
  @Input() connecte = false;

  @Output() retour = new EventEmitter<void>();
  @Output() modifier = new EventEmitter<any>();
  @Output() supprimer = new EventEmitter<number>();
  @Output() notify = new EventEmitter<{ type: 'success' | 'error'; text: string }>();
  @Output() changed = new EventEmitter<void>();

  onglet: 'infos' | 'activites' | 'comites' | 'documents' = 'infos';

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['accord'] && !this.connecte && this.onglet !== 'infos') {
      this.onglet = 'infos';
    }
  }

  classeStatut(statut: string): string {
    switch (statut) {
      case 'ACTIF': return 'green';
      case 'EN_PREPARATION': return 'blue';
      case 'SUSPENDU': return 'amber';
      case 'EXPIRE':
      case 'RESILIE': return 'red';
      default: return '';
    }
  }
}
