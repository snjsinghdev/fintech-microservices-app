import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-form-editor',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule
  ],
  template: `
    <div class="form-editor-container">
      <mat-card>
        <mat-card-header>
          <button mat-icon-button routerLink="/admin/forms">
            <mat-icon>arrow_back</mat-icon>
          </button>
          <mat-card-title>
            <h1>Form Editor - {{ formId === 'new' ? 'Create New Form' : 'Edit Form #' + formId }}</h1>
          </mat-card-title>
        </mat-card-header>

        <mat-card-content>
          <p>Form editor will be implemented here using the Form Builder Admin APIs.</p>
          <p>This will include:</p>
          <ul>
            <li>Form metadata editor (name, type, description)</li>
            <li>Page management (add/edit/delete pages)</li>
            <li>Field builder (drag-and-drop fields)</li>
            <li>Conditional rules editor</li>
            <li>Route configuration</li>
            <li>Preview mode</li>
          </ul>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .form-editor-container {
      padding: 24px;
    }

    mat-card-header {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 24px;
    }

    mat-card-title h1 {
      margin: 0;
      font-size: 28px;
      font-weight: 500;
    }

    ul {
      line-height: 2;
    }
  `]
})
export class FormEditorComponent implements OnInit {
  formId: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.formId = this.route.snapshot.paramMap.get('formId');
  }
}
