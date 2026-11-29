import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { BankingService } from './banking.service';
import { Account, Customer, Dashboard, Transaction } from './banking.models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
  <header class="topbar">
    <div class="brand"><span class="logo">B</span><div><strong>BankWise</strong><small>Retail Banking Portal</small></div></div>
    <div class="user"><span class="avatar">RM</span><span>Relationship Manager</span></div>
  </header>
  <main class="container">
    <section class="welcome">
      <div><p class="eyebrow">BANKING OPERATIONS</p><h1>Good morning, Relationship Manager</h1>
      <p class="muted">Customer and account overview</p></div>
      <button class="outline" (click)="refresh()">↻ Refresh data</button>
    </section>

    <div class="alert error" *ngIf="error">{{ error }}</div>
    <div class="alert success" *ngIf="message">{{ message }}</div>

    <section class="stats" *ngIf="dashboard as d">
      <article class="stat"><span class="stat-label">Total customers</span><strong>{{ d.customers }}</strong><small>Registered customers</small></article>
      <article class="stat"><span class="stat-label">Active accounts</span><strong>{{ d.accounts }}</strong><small>Across customer portfolio</small></article>
      <article class="stat"><span class="stat-label">Transactions</span><strong>{{ d.transactions }}</strong><small>Recorded transactions</small></article>
      <article class="stat highlight"><span class="stat-label">Portfolio balance</span><strong>{{ d.totalDeposits | currency:'INR':'symbol':'1.2-2' }}</strong><small>Demo aggregate balance</small></article>
    </section>

    <section class="panel">
      <div class="section-heading"><div><h2>Customer directory</h2><p class="muted">Customer information and KYC status (demo data)</p></div></div>
      <form class="customer-form" [formGroup]="customerForm" (ngSubmit)="addCustomer()">
        <input placeholder="Customer full name" formControlName="fullName">
        <input placeholder="Email address" type="email" formControlName="email">
        <button class="primary" [disabled]="customerForm.invalid || savingCustomer">Add customer</button>
      </form>
      <div class="table-wrap"><table><thead><tr><th>Customer ID</th><th>Name</th><th>Email</th><th>Status</th></tr></thead>
      <tbody><tr *ngFor="let c of customers"><td>{{ c.customerNumber }}</td><td>{{ c.fullName }}</td><td>{{ c.email }}</td>
      <td><span class="status">{{ c.status }}</span></td></tr>
      <tr *ngIf="!customers.length"><td colspan="4" class="empty">No customers found</td></tr></tbody></table></div>
    </section>

    <section class="panel">
      <div class="section-heading"><div><h2>Accounts</h2><p class="muted">Balances and account ownership</p></div></div>
      <div class="table-wrap"><table><thead><tr><th>Account number</th><th>Customer</th><th>Type</th><th>Available balance</th><th>Status</th><th></th></tr></thead>
      <tbody><tr *ngFor="let a of accounts"><td class="mono">{{ a.accountNumber }}</td><td>{{ a.customerName }}</td><td>{{ a.accountType }}</td>
      <td class="amount">{{ a.balance | currency:'INR':'symbol':'1.2-2' }}</td><td><span class="status">{{ a.status }}</span></td>
      <td><button class="text-button" (click)="showTransactions(a)">History</button></td></tr></tbody></table></div>
    </section>

    <section class="lower-grid">
      <section class="panel">
        <div class="section-heading"><div><h2>Internal funds transfer</h2><p class="muted">Transfer between demo accounts</p></div></div>
        <form [formGroup]="transferForm" (ngSubmit)="submitTransfer()" class="transfer-form">
          <label>From account<select formControlName="fromAccountNumber"><option value="">Select source</option>
            <option *ngFor="let a of accounts" [value]="a.accountNumber">{{ a.accountNumber }} — {{ a.customerName }}</option></select></label>
          <label>To account<select formControlName="toAccountNumber"><option value="">Select destination</option>
            <option *ngFor="let a of accounts" [value]="a.accountNumber">{{ a.accountNumber }} — {{ a.customerName }}</option></select></label>
          <label>Amount (INR)<input type="number" min="0.01" step="0.01" formControlName="amount" placeholder="0.00"></label>
          <label>Description<input formControlName="description" maxlength="120" placeholder="Payment description"></label>
          <button class="primary" [disabled]="transferForm.invalid || transferring">Submit transfer</button>
        </form>
        <p class="hint">Demo only: a successful transfer updates both balances atomically in the backend.</p>
      </section>
      <section class="panel">
        <div class="section-heading"><div><h2>Transaction history</h2><p class="muted">{{ selectedAccount || 'Select an account history' }}</p></div></div>
        <div class="transaction-list">
          <div class="transaction" *ngFor="let t of transactions">
            <div><strong>{{ t.description }}</strong><small>{{ t.reference }} · {{ t.createdAt | date:'medium' }}</small></div>
            <strong [class.credit]="t.type === 'CREDIT'" [class.debit]="t.type === 'DEBIT'">
              {{ t.type === 'DEBIT' ? '-' : '+' }}{{ t.amount | currency:'INR':'symbol':'1.2-2' }}</strong>
          </div>
          <p class="empty" *ngIf="!transactions.length">Choose History on an account to view recent transactions.</p>
        </div>
      </section>
    </section>
    <footer>BankWise demo application · Do not use with real customer or payment data</footer>
  </main>`
})
export class AppComponent implements OnInit {
  private readonly api = inject(BankingService);
  private readonly fb = inject(FormBuilder);

  dashboard: Dashboard | null = null;
  customers: Customer[] = [];
  accounts: Account[] = [];
  transactions: Transaction[] = [];
  selectedAccount = '';
  error = '';
  message = '';
  savingCustomer = false;
  transferring = false;

  customerForm = this.fb.nonNullable.group({
    fullName: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]]
  });
  transferForm = this.fb.nonNullable.group({
    fromAccountNumber: ['', Validators.required],
    toAccountNumber: ['', Validators.required],
    amount: [0, [Validators.required, Validators.min(0.01)]],
    description: ['Internal transfer', [Validators.required, Validators.maxLength(120)]]
  });

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.error = '';
    this.api.getDashboard().subscribe({ next: d => this.dashboard = d, error: e => this.handleError(e) });
    this.api.getCustomers().subscribe({ next: c => this.customers = c, error: e => this.handleError(e) });
    this.api.getAccounts().subscribe({ next: a => this.accounts = a, error: e => this.handleError(e) });
  }

  addCustomer(): void {
    if (this.customerForm.invalid) return;
    this.savingCustomer = true;
    this.api.createCustomer(this.customerForm.getRawValue()).subscribe({
      next: c => {
        this.customers = [c, ...this.customers];
        this.customerForm.reset();
        this.message = `Customer ${c.customerNumber} created successfully.`;
        this.savingCustomer = false;
        this.refresh();
      },
      error: e => { this.handleError(e); this.savingCustomer = false; }
    });
  }

  showTransactions(account: Account): void {
    this.selectedAccount = account.accountNumber;
    this.api.getTransactions(account.accountNumber).subscribe({
      next: t => this.transactions = t, error: e => this.handleError(e)
    });
  }

  submitTransfer(): void {
    if (this.transferForm.invalid) return;
    const value = this.transferForm.getRawValue();
    if (value.fromAccountNumber === value.toAccountNumber) {
      this.error = 'Source and destination accounts must be different.';
      return;
    }
    this.transferring = true;
    this.api.transfer(value).subscribe({
      next: () => {
        this.message = 'Transfer completed successfully.';
        this.error = '';
        this.transferring = false;
        this.transferForm.patchValue({ amount: 0 });
        this.refresh();
        if (this.selectedAccount) {
          const selected = this.accounts.find(a => a.accountNumber === this.selectedAccount);
          if (selected) this.showTransactions(selected);
        }
      },
      error: e => { this.handleError(e); this.transferring = false; }
    });
  }

  private handleError(error: { error?: { message?: string }; message?: string }): void {
    this.error = error.error?.message ?? error.message ?? 'Unexpected error. Please try again.';
    this.message = '';
  }
}
