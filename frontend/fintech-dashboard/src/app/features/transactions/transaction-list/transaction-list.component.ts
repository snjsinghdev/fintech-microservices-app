import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-transaction-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './transaction-list.component.html',
  styleUrls: ['./transaction-list.component.scss']
})
export class TransactionListComponent implements OnInit {
  transactions: any[] = [];
  loading = true;

  ngOnInit(): void {
    this.loadTransactions();
  }

  private loadTransactions(): void {
    // TODO: Implement API call to fetch transactions
    setTimeout(() => {
      this.transactions = [
        { id: 1, type: 'credit', description: 'Salary Deposit', amount: 5000, date: new Date(), status: 'completed' },
        { id: 2, type: 'debit', description: 'Rent Payment', amount: -1500, date: new Date(Date.now() - 86400000), status: 'completed' },
        { id: 3, type: 'debit', description: 'Grocery Shopping', amount: -250, date: new Date(Date.now() - 172800000), status: 'completed' },
        { id: 4, type: 'credit', description: 'Refund', amount: 75, date: new Date(Date.now() - 259200000), status: 'completed' },
        { id: 5, type: 'debit', description: 'Utilities', amount: -150, date: new Date(Date.now() - 345600000), status: 'completed' },
        { id: 6, type: 'debit', description: 'Restaurant', amount: -85, date: new Date(Date.now() - 432000000), status: 'completed' },
        { id: 7, type: 'credit', description: 'Freelance Payment', amount: 1200, date: new Date(Date.now() - 518400000), status: 'completed' },
        { id: 8, type: 'debit', description: 'Gas Station', amount: -60, date: new Date(Date.now() - 604800000), status: 'completed' }
      ];
      this.loading = false;
    }, 500);
  }

  getTransactionClass(type: string): string {
    return type === 'credit' ? 'transaction-credit' : 'transaction-debit';
  }
}
