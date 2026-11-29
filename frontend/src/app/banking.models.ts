export interface Customer {
  id: number; customerNumber: string; fullName: string; email: string; status: string;
}
export interface Account {
  id: number; accountNumber: string; accountType: string; balance: number;
  currency: string; status: string; customerName: string;
}
export interface Transaction {
  reference: string; type: string; amount: number; status: string;
  description: string; createdAt: string;
}
export interface Dashboard {
  customers: number; accounts: number; transactions: number; totalDeposits: number;
}
export interface TransferRequest {
  fromAccountNumber: string; toAccountNumber: string; amount: number; description: string;
}
