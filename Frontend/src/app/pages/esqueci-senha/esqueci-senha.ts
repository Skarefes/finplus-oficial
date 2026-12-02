import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-esqueci-senha',
  imports: [FormsModule, RouterLink],
  templateUrl: './esqueci-senha.html',
  styleUrl: '../login/login.css', // reaproveita o visual do login
})
export class EsqueciSenha {
  private auth = inject(AuthService);

  email = '';
  enviando = signal(false);
  enviado = signal(false);
  erro = signal('');

  enviar() {
    this.enviando.set(true);
    this.erro.set('');

    this.auth.esqueciSenha(this.email).subscribe({
      next: () => {
        this.enviando.set(false);
        this.enviado.set(true);
      },
      error: (e) => {
        this.enviando.set(false);
        this.erro.set(
          e.status === 0
            ? 'Sem conexão com o servidor. Tente novamente.'
            : 'Não foi possível enviar. Tente novamente.',
        );
      },
    });
  }
}
