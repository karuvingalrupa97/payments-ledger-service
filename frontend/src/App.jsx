
import { useState, useEffect } from 'react';
import AccountCard from './AccountCard';
import './App.css';

function App() {

  // Store accounts retrieved from the backend
  const [accounts, setAccounts] = useState([]);

  // Store form input values
  const [accountHolder, setAccountHolder] = useState('');
  const [openingBalance, setOpeningBalance] = useState('');

  // Store loading and error information
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Fetch accounts from Spring Boot when component loads
  useEffect(() => {

    async function fetchAccounts() {
      try {
        const response = await fetch(
            'http://localhost:8080/api/accounts'
        );

        if (!response.ok) {
          throw new Error('Failed to fetch accounts');
        }

        const data = await response.json();

        setAccounts(data);

      } catch (err) {
        setError(err.message);

      } finally {
        setLoading(false);
      }
    }

    fetchAccounts();

  }, []);

  // Calculate total balance
  const totalBalance = accounts.reduce(
      (total, account) => total + Number(account.balance),
      0
  );

  // Handle account creation (currently frontend-only)
  function handleCreateAccount(event) {
    event.preventDefault();

    const newAccount = {
      accountId: Math.max(
          ...accounts.map(a => a.accountId),
          0
      ) + 1,

      accountHolder: accountHolder,
      balance: Number(openingBalance)
    };

    setAccounts(previousAccounts => [
      ...previousAccounts,
      newAccount
    ]);

    setAccountHolder('');
    setOpeningBalance('');
  }

  // Show loading message
  if (loading) {
    return <h2>Loading accounts...</h2>;
  }

  // Show error message
  if (error) {
    return <h2>Error: {error}</h2>;
  }

  return (
      <div className="dashboard">

        <header className="dashboard-header">
          <h1>Payments Dashboard</h1>
          <p>Manage your accounts and transactions</p>
        </header>

        <section className="summary-card">
          <p>Total Account Balance</p>
          <h2>${totalBalance.toFixed(2)}</h2>
          <p>{accounts.length} Active Accounts</p>
        </section>

        <section className="create-account-section">
          <h2>Create New Account</h2>

          <form onSubmit={handleCreateAccount}>

            <input
                type="text"
                placeholder="Account holder name"
                value={accountHolder}
                onChange={event =>
                    setAccountHolder(event.target.value)
                }
                required
            />

            <input
                type="number"
                placeholder="Opening balance"
                min="0"
                step="0.01"
                value={openingBalance}
                onChange={event =>
                    setOpeningBalance(event.target.value)
                }
                required
            />

            <button type="submit">
              Create Account
            </button>

          </form>
        </section>

        <section className="accounts-section">
          <h2>My Accounts</h2>

          <div className="accounts-container">

            {accounts.map(account => (
                <AccountCard
                    key={account.accountId}
                    accountId={account.accountId}
                    accountHolder={account.accountHolder}
                    balance={Number(account.balance)}
                />
            ))}

          </div>
        </section>

      </div>
  );
}

export default App;
