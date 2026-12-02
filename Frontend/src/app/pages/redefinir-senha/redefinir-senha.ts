// redefinir-senha.ts
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-redefinir-senha',
  imports: [FormsModule, RouterLink],
  templateUrl: './redefinir-senha.html',
  styleUrl: '../login/login.css',
})
export class RedefinirSenha {
  private auth = inject(AuthService);
  private rota = inject(ActivatedRoute);

  // o link do e-mail é /redefinir-senha?token=...
  token = this.rota.snapshot.queryParamMap.get('token') ?? '';

  novaSenha = '';
  confirmarSenha = '';
  enviando = signal(false);
  concluido = signal(false);
  erro = signal('');

  redefinir() {
    this.erro.set('');

    if (this.novaSenha !== this.confirmarSenha) {
      this.erro.set('A confirmação não é igual à nova senha.');
      return;
    }

    this.enviando.set(true);
    this.auth.redefinirSenha(this.token, this.novaSenha).subscribe({
      next: () => {
        this.enviando.set(false);
        this.concluido.set(true);
      },
      error: (e) => {
        this.enviando.set(false);
        this.erro.set(
          typeof e.error === 'string' ? e.error : 'Não foi possível redefinir. Peça um novo link.',
        );
      },
    });
  }
}