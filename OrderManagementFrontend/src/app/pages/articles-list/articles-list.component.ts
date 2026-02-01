import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ArticleControllerService } from '@generated/ordermanagement/api/articleController.service';
import { ArticleDTO, PageArticleDTO } from '@generated/ordermanagement/model/models';
import { TranslatePipe } from "@ngx-translate/core";
import { MatTableModule } from "@angular/material/table";
import { AuthService } from "../../auth.service";
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { UpsertArticleDialogComponent } from '../upsert-article-dialog/upsert-article-dialog.component';

@Component({
  selector: 'app-articles-list',
  standalone: true,
  imports: [CommonModule, RouterLink, TranslatePipe, MatTableModule, MatButtonModule, MatDialogModule],
  templateUrl: './articles-list.component.html',
  styleUrl: './articles-list.component.scss'
})
export class ArticlesListComponent {

  articles: ArticleDTO[] = [];
  loading = true;
  error: string | undefined;
  tableColumns: string[] = ['id', 'name', 'articleNumber', 'type'];
  private readonly authService = inject(AuthService);

  constructor(private api: ArticleControllerService, private dialog: MatDialog) {
    this.listArticles();
  }

  private listArticles() {
    this.api.listArticles({ page: 0, size: 50 }).subscribe({
      next: (page: PageArticleDTO) => {
        this.articles = page.content ?? [];
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load articles';
        this.loading = false;
      }
    });
  }

  canCreate() {
    return this.authService.isAdmin();
  }

  openEdit() {
      const ref = this.dialog.open(UpsertArticleDialogComponent, {
        width: '520px',
        data: {mode: 'create'}
      });
      ref.afterClosed().subscribe(result => {
      if (result && result.updated) {
       this.listArticles();
      }
    });
  }

}
