function AccountCard({ accountHolder, accountId, balance }) {
    return (
      <div className="account-card">
        <h3>{accountHolder}</h3>
        <p>Account ID: {accountId}</p>
        <h2>${balance.toFixed(2)}</h2>
      </div>
    );
  }
  export default AccountCard;