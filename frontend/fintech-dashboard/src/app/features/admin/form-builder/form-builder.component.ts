import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

interface FormDefinition {
  id: number;
  formType: string;
  formName: string;
  description: string;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  version: number;
  isMultiPage: boolean;
  pageCount: number;
  fieldCount: number;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

@Component({
  selector: 'app-form-builder',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    HttpClientModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatCardModule,
    MatChipsModule,
    MatTooltipModule,
    MatDialogModule
  ],
  template: `
    <div class="form-builder-container">
      <mat-card>
        <mat-card-header>
          <mat-card-title>
            <h1>Form Builder</h1>
          </mat-card-title>
          <button mat-raised-button color="primary" (click)="createNewForm()">
            <mat-icon>add</mat-icon>
            Create New Form
          </button>
        </mat-card-header>

        <mat-card-content>
          <div class="table-container">
            <table mat-table [dataSource]="forms" class="forms-table">
              <!-- Form Name Column -->
              <ng-container matColumnDef="formName">
                <th mat-header-cell *matHeaderCellDef>Form Name</th>
                <td mat-cell *matCellDef="let form">
                  <div class="form-name">
                    <strong>{{ form.formName }}</strong>
                    <small>{{ form.formType }}</small>
                  </div>
                </td>
              </ng-container>

              <!-- Status Column -->
              <ng-container matColumnDef="status">
                <th mat-header-cell *matHeaderCellDef>Status</th>
                <td mat-cell *matCellDef="let form">
                  <mat-chip [color]="getStatusColor(form.status)">
                    {{ form.status }}
                  </mat-chip>
                </td>
              </ng-container>

              <!-- Version Column -->
              <ng-container matColumnDef="version">
                <th mat-header-cell *matHeaderCellDef>Version</th>
                <td mat-cell *matCellDef="let form">v{{ form.version }}</td>
              </ng-container>

              <!-- Pages Column -->
              <ng-container matColumnDef="pages">
                <th mat-header-cell *matHeaderCellDef>Pages</th>
                <td mat-cell *matCellDef="let form">
                  {{ form.isMultiPage ? form.pageCount + ' pages' : 'Single page' }}
                </td>
              </ng-container>

              <!-- Fields Column -->
              <ng-container matColumnDef="fields">
                <th mat-header-cell *matHeaderCellDef>Fields</th>
                <td mat-cell *matCellDef="let form">{{ form.fieldCount }} fields</td>
              </ng-container>

              <!-- Created Column -->
              <ng-container matColumnDef="created">
                <th mat-header-cell *matHeaderCellDef>Created</th>
                <td mat-cell *matCellDef="let form">
                  <div class="created-info">
                    <small>{{ form.createdAt | date: 'short' }}</small>
                    <small>by {{ form.createdBy }}</small>
                  </div>
                </td>
              </ng-container>

              <!-- Actions Column -->
              <ng-container matColumnDef="actions">
                <th mat-header-cell *matHeaderCellDef>Actions</th>
                <td mat-cell *matCellDef="let form">
                  <button mat-icon-button [routerLink]="['/admin/forms', form.id]" matTooltip="Edit Form">
                    <mat-icon>edit</mat-icon>
                  </button>
                  <button mat-icon-button (click)="cloneForm(form)" matTooltip="Clone Form">
                    <mat-icon>content_copy</mat-icon>
                  </button>
                  <button mat-icon-button (click)="publishForm(form)" 
                          *ngIf="form.status === 'DRAFT'" 
                          matTooltip="Publish Form">
                    <mat-icon>publish</mat-icon>
                  </button>
                  <button mat-icon-button (click)="deleteForm(form)" 
                          [disabled]="form.status === 'PUBLISHED'"
                          matTooltip="Delete Form">
                    <mat-icon>delete</mat-icon>
                  </button>
                </td>
              </ng-container>

              <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
              <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
            </table>
          </div>

          <div *ngIf="forms.length === 0" class="no-forms">
            <mat-icon>description</mat-icon>
            <p>No forms found. Create your first form to get started!</p>
            <button mat-raised-button color="primary" (click)="createNewForm()">
              Create New Form
            </button>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .form-builder-container {
      padding: 24px;
    }

    mat-card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
    }

    mat-card-title h1 {
      margin: 0;
      font-size: 28px;
      font-weight: 500;
    }

    .table-container {
      width: 100%;
      overflow-x: auto;
    }

    .forms-table {
      width: 100%;
    }

    .form-name {
      display: flex;
      flex-direction: column;
      gap: 4px;
    }

    .form-name strong {
      font-size: 14px;
    }

    .form-name small {
      color: rgba(0, 0, 0, 0.54);
      font-size: 12px;
    }

    .created-info {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    .created-info small {
      color: rgba(0, 0, 0, 0.54);
      font-size: 12px;
    }

    .no-forms {
      text-align: center;
      padding: 48px 24px;
    }

    .no-forms mat-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      color: rgba(0, 0, 0, 0.26);
      margin-bottom: 16px;
    }

    .no-forms p {
      color: rgba(0, 0, 0, 0.54);
      margin-bottom: 24px;
    }

    mat-chip {
      font-size: 12px;
      min-height: 24px;
      padding: 4px 12px;
    }
  `]
})
export class FormBuilderComponent implements OnInit {
  forms: FormDefinition[] = [];
  displayedColumns: string[] = ['formName', 'status', 'version', 'pages', 'fields', 'created', 'actions'];

  constructor(
    private http: HttpClient,
    private router: Router,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.loadForms();
  }

  loadForms(): void {
    const apiUrl = `${environment.apiUrl}/form-config/api/admin/forms`;
    this.http.get<{ content: FormDefinition[] }>(apiUrl, {
      headers: { 'X-User-Name': 'superadmin' }
    }).subscribe({
      next: (response) => {
        this.forms = response.content;
      },
      error: (error) => {
        console.error('Error loading forms:', error);
      }
    });
  }

  createNewForm(): void {
    this.router.navigate(['/admin/forms/new']);
  }

  cloneForm(form: FormDefinition): void {
    const apiUrl = `${environment.apiUrl}/form-config/api/admin/forms/${form.id}/clone`;
    this.http.post(apiUrl, {}, {
      headers: { 'X-User-Name': 'superadmin' }
    }).subscribe({
      next: () => {
        this.loadForms();
      },
      error: (error) => {
        console.error('Error cloning form:', error);
      }
    });
  }

  publishForm(form: FormDefinition): void {
    if (confirm(`Publish form "${form.formName}"? This will make it available for users.`)) {
      const apiUrl = `${environment.apiUrl}/form-config/api/admin/forms/${form.id}/publish`;
      this.http.post(apiUrl, {}, {
        headers: { 'X-User-Name': 'superadmin' }
      }).subscribe({
        next: () => {
          this.loadForms();
        },
        error: (error) => {
          console.error('Error publishing form:', error);
        }
      });
    }
  }

  deleteForm(form: FormDefinition): void {
    if (form.status === 'PUBLISHED') {
      alert('Cannot delete published forms. Archive them first.');
      return;
    }

    if (confirm(`Delete form "${form.formName}"? This action cannot be undone.`)) {
      const apiUrl = `${environment.apiUrl}/form-config/api/admin/forms/${form.id}`;
      this.http.delete(apiUrl, {
        headers: { 'X-User-Name': 'superadmin' }
      }).subscribe({
        next: () => {
          this.loadForms();
        },
        error: (error) => {
          console.error('Error deleting form:', error);
        }
      });
    }
  }

  getStatusColor(status: string): 'primary' | 'accent' | 'warn' | undefined {
    switch (status) {
      case 'PUBLISHED': return 'primary';
      case 'DRAFT': return 'accent';
      case 'ARCHIVED': return 'warn';
      default: return undefined;
    }
  }
}
