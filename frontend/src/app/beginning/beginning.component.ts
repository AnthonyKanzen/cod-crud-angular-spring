
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, MatPaginatorIntl, PageEvent } from '@angular/material/paginator';
import { Beginning } from '../models/beginning';
import { BeginningService } from '../services/beginning.service';
import { ErrorDialogComponent } from '../error-dialog/error-dialog.component';
import { CategoriesPipe } from '../pipes/categories.pipe';
import { DeleteDialogComponent } from '../delete-dialog/delete-dialog.component';

@Component({
  selector: 'app-beginning',
  imports: [
    MatTableModule,
    MatToolbarModule,
    MatProgressSpinnerModule,
    MatDialogModule,
    MatIconModule,
    MatSnackBarModule,
    MatTooltipModule,
    MatPaginatorModule,
    CategoriesPipe
  ],
  providers: [
    {
      provide: MatPaginatorIntl,
      useFactory: () => {
        const paginatorIntl = new MatPaginatorIntl();

        paginatorIntl.itemsPerPageLabel = 'Itens por página:';
        paginatorIntl.nextPageLabel = 'Próxima página';
        paginatorIntl.previousPageLabel = 'Página anterior';
        paginatorIntl.firstPageLabel = 'Primeira página';
        paginatorIntl.lastPageLabel = 'Última página';

        paginatorIntl.getRangeLabel = (page, pageSize, length) => {
          if (length === 0 || pageSize === 0) {
            return `0 de ${length}`;
          }

          const startIndex = page * pageSize;
          const endIndex = Math.min(startIndex + pageSize, length);

          return `${startIndex + 1}–${endIndex} de ${length}`;
        };

        return paginatorIntl;
      }
    }
  ],
  templateUrl: './beginning.component.html',
  styleUrl: './beginning.component.scss'
})
export class BeginningComponent implements OnInit {
  beginning: Beginning[] = [];
  displayedColumns = ['name', 'category', 'actions'];
  loading = true;

  totalElements = 0;
  pageIndex = 0;
  pageSize = 10;

  constructor(
    private beginningService: BeginningService,
    private dialog: MatDialog,
    private route: ActivatedRoute,
    private snackBar: MatSnackBar,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCourses();
  }

  loadCourses(): void {
    this.loading = true;

    this.beginningService.list(this.pageIndex, this.pageSize).subscribe({
      next: data => {
        this.beginning = data.content;
        this.totalElements = data.totalElements;
        this.loading = false;
      },
      error: error => {
        console.error(error);
        this.loading = false;
        this.dialog.open(ErrorDialogComponent, { width: '380px' });
      }
    });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadCourses();
  }

  onAdd(): void {
    this.router.navigate(['new'], { relativeTo: this.route });
  }

  onEdit(beginning: Beginning): void {
    this.router.navigate(['edit', beginning.id], { relativeTo: this.route });
  }

  onDelete(beginning: Beginning): void {
    const dialogRef = this.dialog.open(DeleteDialogComponent, { width: '380px' });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.beginningService.delete(beginning.id.toString()).subscribe({
          next: () => {
            this.loadCourses();
            this.snackBar.open('Curso excluído com sucesso!', 'Fechar', { duration: 3000 });
          },
          error: error => {
            console.error('Erro ao excluir o curso:', error);
            this.snackBar.open('Erro ao excluir o curso!', 'Fechar', { duration: 3000 });
          }
        });
      }
    });
  }
}
