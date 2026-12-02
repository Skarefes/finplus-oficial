import { Component, signal } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-configuracoes',
  imports: [FormsModule],
  templateUrl: './configuracoes.html',
  styleUrl: './configuracoes.css',
})

export class Configuracoes {
  erro = '';
  senhaAtual = '';
  novaSenha = '';
  confirmarSenha = '';
  erroSenha = signal('');
  sucessoSenha = signal(false);
  salvandoSenha = signal(false);
  mostrarFormularioSenha = false;

  constructor(private auth: AuthService) {}

  excluirConta() {
    const confirmou = confirm(
      'Isso apagará sua conta e TODAS as suas transações. Essa ação não pode ser desfeita. Continuar?',
    );
    if (!confirmou) {
      return;
    }

    this.auth.excluirConta().subscribe({
      next: () => this.auth.logout(),
      error: () => (this.erro = 'Não foi possível excluir a conta. Tente novamente.'),
    });
  }

  trocarSenha(){
    this.erroSenha.set('');
    this.sucessoSenha.set(false);

    if (this.novaSenha !== this.confirmarSenha){
      this.erroSenha.set('A confirmação não é igual á senha nova.')
      return;
    }

    this.salvandoSenha.set(true);
    this.auth.trocarSenha(this.senhaAtual, this.novaSenha).subscribe({
      next: () => {
        this.salvandoSenha.set(false);
        this.sucessoSenha.set(true);
        this.senhaAtual = this.novaSenha = this.confirmarSenha = '';
        this.mostrarFormularioSenha = false;
      },
      error: (e => {
        this.salvandoSenha.set(false);
        this.erroSenha.set(typeof e.error === 'string' ? e.error : 'Não foi possível trocar a senha.')
      })
    })
  }
}