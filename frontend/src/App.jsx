import React, { useState, useEffect } from 'react';
import { 
  Wallet as WalletIcon, 
  ArrowUpRight, 
  ArrowDownLeft, 
  Brain, 
  Store, 
  Bell, 
  LogOut, 
  Plus, 
  ShieldAlert, 
  DollarSign, 
  CreditCard, 
  Send, 
  RefreshCw, 
  Sliders, 
  CheckCircle2, 
  XCircle, 
  AlertCircle, 
  Calendar, 
  Sparkles, 
  Star, 
  User,
  ShieldCheck
} from 'lucide-react';
import { api } from './services/api';

export default function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [currentUser, setCurrentUser] = useState(null);
  const [activeTab, setActiveTab] = useState('dashboard'); // dashboard, transfers, ai, merchants
  
  // Auth Form State
  const [isLogin, setIsLogin] = useState(true);
  const [authEmail, setAuthEmail] = useState('');
  const [authPassword, setAuthPassword] = useState('');
  const [authName, setAuthName] = useState('');
  const [authPhone, setAuthPhone] = useState('');
  const [authRole, setAuthRole] = useState('USER');
  const [authError, setAuthError] = useState('');

  // Domain States
  const [wallet, setWallet] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [merchants, setMerchants] = useState([]);
  const [aiReports, setAiReports] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [showNotifications, setShowNotifications] = useState(false);

  // Modals / Form Triggers
  const [depositAmount, setDepositAmount] = useState('');
  const [limitAmount, setLimitAmount] = useState('');
  
  // Payments State
  const [paymentMethod, setPaymentMethod] = useState('UPI'); // UPI, WALLET, CARD
  const [payAmount, setPayAmount] = useState('');
  const [payEmail, setPayEmail] = useState('');
  const [payWalletId, setPayWalletId] = useState('');
  const [payUpiId, setPayUpiId] = useState('');
  const [payMerchantId, setPayMerchantId] = useState('');
  const [selectedGateway, setSelectedGateway] = useState('STRIPE');
  const [cardNumber, setCardNumber] = useState('');
  const [cardExpiry, setCardExpiry] = useState('');
  const [cardCvv, setCardCvv] = useState('');
  
  const [paymentStatus, setPaymentStatus] = useState(null); // success, error, pending
  const [paymentMessage, setPaymentMessage] = useState('');
  const [lastAssessedRisk, setLastAssessedRisk] = useState(null);

  // Merchant creation state
  const [merchantName, setMerchantName] = useState('');
  const [merchantUpi, setMerchantUpi] = useState('');
  const [merchantCategory, setMerchantCategory] = useState('Shopping');

  // AI execution
  const [aiLoading, setAiLoading] = useState(false);

  // App initialization
  useEffect(() => {
    const user = api.getCurrentUser();
    if (user) {
      setIsAuthenticated(true);
      setCurrentUser(user);
      loadDashboardData();
    }
  }, []);

  const loadDashboardData = async () => {
    try {
      const walletData = await api.getWallet();
      setWallet(walletData);
      
      const history = await api.getHistory();
      setTransactions(history);

      const merchantList = await api.getMerchants();
      setMerchants(merchantList);

      const reports = await api.getAIReports();
      setAiReports(reports);

      const alerts = await api.getNotifications();
      setNotifications(alerts);
    } catch (err) {
      console.error("Error loading dashboard data:", err);
    }
  };

  const handleAuthSubmit = async (e) => {
    e.preventDefault();
    setAuthError('');
    try {
      if (isLogin) {
        const response = await api.login(authEmail, authPassword);
        setCurrentUser(response);
        setIsAuthenticated(true);
        loadDashboardData();
      } else {
        await api.register(authName, authEmail, authPassword, authPhone, authRole);
        setAuthError('Registration successful! Please login.');
        setIsLogin(true);
      }
    } catch (err) {
      setAuthError(err.message || 'Authentication failed');
    }
  };

  const handleLogout = () => {
    api.logout();
    setIsAuthenticated(false);
    setCurrentUser(null);
    setWallet(null);
    setTransactions([]);
    setMerchants([]);
    setAiReports([]);
    setNotifications([]);
  };

  const handleDeposit = async (e) => {
    e.preventDefault();
    try {
      const updated = await api.deposit(parseFloat(depositAmount));
      setWallet(updated);
      setDepositAmount('');
      loadDashboardData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handleLimitUpdate = async (e) => {
    e.preventDefault();
    try {
      const updated = await api.updateLimit(parseFloat(limitAmount));
      setWallet(updated);
      setLimitAmount('');
      loadDashboardData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handlePaymentSubmit = async (e) => {
    e.preventDefault();
    setPaymentStatus('pending');
    setPaymentMessage('');
    setLastAssessedRisk(null);

    const payload = {
      amount: parseFloat(payAmount),
      paymentMethod,
      gatewayName: selectedGateway
    };

    if (paymentMethod === 'WALLET') {
      if (payEmail) payload.receiverEmail = payEmail;
      else if (payWalletId) payload.receiverWalletId = parseInt(payWalletId);
    } else if (paymentMethod === 'UPI') {
      payload.upiId = payUpiId;
      if (payMerchantId) payload.merchantId = parseInt(payMerchantId);
    } else if (paymentMethod === 'CARD') {
      payload.cardNumber = cardNumber;
      payload.cardExpiry = cardExpiry;
      payload.cardCvv = cardCvv;
    }

    try {
      const tx = await api.createTransaction(payload);
      setPaymentStatus('success');
      setPaymentMessage(`Payment successful! Transaction ID: ${tx.transactionId}`);
      setLastAssessedRisk(tx.riskScore);
      
      // Clear forms
      setPayAmount('');
      setPayEmail('');
      setPayWalletId('');
      setPayUpiId('');
      setCardNumber('');
      setCardExpiry('');
      setCardCvv('');
      setPayMerchantId('');

      // Refresh data
      loadDashboardData();
    } catch (err) {
      setPaymentStatus('error');
      setPaymentMessage(err.message || 'Payment failed');
    }
  };

  const handleRegisterMerchant = async (e) => {
    e.preventDefault();
    try {
      await api.createMerchant({
        businessName: merchantName,
        upiId: merchantUpi,
        category: merchantCategory
      });
      setMerchantName('');
      setMerchantUpi('');
      loadDashboardData();
    } catch (err) {
      alert(err.message);
    }
  };

  const triggerAIReport = async () => {
    setAiLoading(true);
    try {
      await api.generateAIReport('WEEKLY');
      loadDashboardData();
    } catch (err) {
      alert(err.message);
    } finally {
      setAiLoading(false);
    }
  };

  const markNotificationRead = async (id) => {
    try {
      await api.markNotificationRead(id);
      loadDashboardData();
    } catch (err) {
      console.error(err);
    }
  };

  const markAllRead = async () => {
    try {
      await api.markAllNotificationsRead();
      loadDashboardData();
    } catch (err) {
      console.error(err);
    }
  };

  if (!isAuthenticated) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh', padding: '1rem' }}>
        <div className="glass-card animate-fade-in" style={{ width: '100%', maxWidth: '420px' }}>
          <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
            <div style={{ display: 'inline-flex', padding: '1rem', borderRadius: '50%', backgroundColor: 'var(--primary-glow)', color: 'hsl(var(--primary))', marginBottom: '1rem' }}>
              <WalletIcon size={32} />
            </div>
            <h2>HazyWallet</h2>
            <p style={{ color: 'hsl(var(--text-muted))', marginTop: '0.5rem' }}>AI-Driven Wallet & Risk Engine</p>
          </div>

          {authError && (
            <div className={`alert ${authError.includes('successful') ? 'alert-success' : 'alert-danger'}`}>
              <AlertCircle size={20} />
              <span>{authError}</span>
            </div>
          )}

          <form onSubmit={handleAuthSubmit}>
            {!isLogin && (
              <>
                <div style={{ marginBottom: '1.25rem' }}>
                  <label htmlFor="authName">Full Name</label>
                  <input 
                    id="authName"
                    type="text" 
                    placeholder="John Doe" 
                    value={authName} 
                    onChange={e => setAuthName(e.target.value)} 
                    required 
                  />
                </div>
                <div style={{ marginBottom: '1.25rem' }}>
                  <label htmlFor="authPhone">Phone Number</label>
                  <input 
                    id="authPhone"
                    type="text" 
                    placeholder="+1 555-0199" 
                    value={authPhone} 
                    onChange={e => setAuthPhone(e.target.value)} 
                    required 
                  />
                </div>
                <div style={{ marginBottom: '1.25rem' }}>
                  <label htmlFor="authRole">Account Type</label>
                  <select 
                    id="authRole"
                    value={authRole} 
                    onChange={e => setAuthRole(e.target.value)}
                  >
                    <option value="USER">Personal User</option>
                    <option value="MERCHANT">Business Merchant</option>
                  </select>
                </div>
              </>
            )}

            <div style={{ marginBottom: '1.25rem' }}>
              <label htmlFor="authEmail">Email Address</label>
              <input 
                id="authEmail"
                type="email" 
                placeholder="john@example.com" 
                value={authEmail} 
                onChange={e => setAuthEmail(e.target.value)} 
                required 
              />
            </div>

            <div style={{ marginBottom: '1.5rem' }}>
              <label htmlFor="authPassword">Password</label>
              <input 
                id="authPassword"
                type="password" 
                placeholder="••••••••" 
                value={authPassword} 
                onChange={e => setAuthPassword(e.target.value)} 
                required 
              />
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%', padding: '0.85rem' }}>
              {isLogin ? 'Sign In' : 'Create Account'}
            </button>
          </form>

          <div style={{ textAlign: 'center', marginTop: '1.5rem' }}>
            <button 
              onClick={() => setIsLogin(!isLogin)} 
              style={{ background: 'none', border: 'none', color: 'hsl(var(--primary))', fontWeight: '500', cursor: 'pointer' }}
            >
              {isLogin ? "Don't have an account? Sign Up" : 'Already have an account? Sign In'}
            </button>
          </div>
        </div>
      </div>
    );
  }

  const unreadNotifications = notifications.filter(n => n.status === 'UNREAD');

  return (
    <div style={{ display: 'flex', minHeight: '100vh', flexDirection: 'column' }}>
      
      {/* Top Navbar */}
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '1rem 2rem', borderBottom: '1px solid hsl(var(--card-border))', backgroundColor: 'hsl(var(--card) / 0.5)', position: 'relative', zIndex: 10 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <WalletIcon size={28} style={{ color: 'hsl(var(--primary))' }} />
          <h1 style={{ fontSize: '1.5rem', fontWeight: '800' }}>HazyWallet</h1>
          <span className="badge badge-success" style={{ marginLeft: '0.5rem' }}>Active Engine</span>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
          {/* Notification Icon */}
          <div style={{ position: 'relative' }}>
            <button 
              onClick={() => setShowNotifications(!showNotifications)}
              style={{ background: 'none', border: 'none', color: 'hsl(var(--text-main))', cursor: 'pointer', display: 'flex', alignItems: 'center' }}
            >
              <Bell size={22} />
              {unreadNotifications.length > 0 && (
                <span style={{ position: 'absolute', top: '-5px', right: '-5px', backgroundColor: 'hsl(var(--danger))', color: 'white', fontSize: '0.65rem', padding: '2px 5px', borderRadius: '50%', fontWeight: '700' }}>
                  {unreadNotifications.length}
                </span>
              )}
            </button>

            {showNotifications && (
              <div className="glass-card" style={{ position: 'absolute', right: 0, marginTop: '0.75rem', width: '320px', padding: '1rem', zIndex: 100, maxHeight: '400px', overflowY: 'auto' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem', borderBottom: '1px solid hsl(var(--card-border))', paddingBottom: '0.5rem' }}>
                  <h4 style={{ margin: 0 }}>Alerts & Notifications</h4>
                  {unreadNotifications.length > 0 && (
                    <button onClick={markAllRead} style={{ background: 'none', border: 'none', color: 'hsl(var(--primary))', fontSize: '0.75rem', cursor: 'pointer', fontWeight: '600' }}>
                      Mark all read
                    </button>
                  )}
                </div>
                {notifications.length === 0 ? (
                  <p style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', padding: '1rem 0' }}>No notifications</p>
                ) : (
                  notifications.map(n => (
                    <div key={n.id} style={{ padding: '0.5rem 0', borderBottom: '1px solid hsl(var(--card-border) / 0.5)', opacity: n.status === 'READ' ? 0.6 : 1, display: 'flex', flexDirection: 'column', gap: '0.25rem' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <span style={{ fontWeight: '600', fontSize: '0.85rem' }}>{n.title}</span>
                        {n.status === 'UNREAD' && (
                          <button onClick={() => markNotificationRead(n.id)} style={{ background: 'none', border: 'none', color: 'hsl(var(--primary))', fontSize: '0.7rem', cursor: 'pointer' }}>Mark read</button>
                        )}
                      </div>
                      <p style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))', margin: 0 }}>{n.message}</p>
                      <span style={{ fontSize: '0.65rem', color: 'hsl(var(--text-muted) / 0.5)' }}>{new Date(n.createdAt).toLocaleString()}</span>
                    </div>
                  ))
                )}
              </div>
            )}
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <User size={18} style={{ color: 'hsl(var(--primary))' }} />
            <span style={{ fontSize: '0.9rem', fontWeight: '500' }}>{currentUser?.name}</span>
          </div>

          <button onClick={handleLogout} className="btn btn-secondary" style={{ padding: '0.5rem' }}>
            <LogOut size={16} />
          </button>
        </div>
      </header>

      {/* Main Workspace */}
      <div style={{ display: 'flex', flex: 1 }}>
        
        {/* Sidebar */}
        <nav style={{ width: '220px', borderRight: '1px solid hsl(var(--card-border))', padding: '2rem 1rem', display: 'flex', flexDirection: 'column', gap: '0.75rem', backgroundColor: 'hsl(var(--card) / 0.2)' }}>
          <button 
            onClick={() => setActiveTab('dashboard')} 
            className={`btn ${activeTab === 'dashboard' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ justifyContent: 'flex-start', width: '100%' }}
          >
            <WalletIcon size={18} />
            Dashboard
          </button>
          
          <button 
            onClick={() => setActiveTab('transfers')} 
            className={`btn ${activeTab === 'transfers' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ justifyContent: 'flex-start', width: '100%' }}
          >
            <ArrowUpRight size={18} />
            Transfer Funds
          </button>

          <button 
            onClick={() => setActiveTab('ai')} 
            className={`btn ${activeTab === 'ai' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ justifyContent: 'flex-start', width: '100%' }}
          >
            <Brain size={18} />
            AI Audit Reports
          </button>

          <button 
            onClick={() => setActiveTab('merchants')} 
            className={`btn ${activeTab === 'merchants' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ justifyContent: 'flex-start', width: '100%' }}
          >
            <Store size={18} />
            Merchants Panel
          </button>
        </nav>

        {/* Viewport Content */}
        <main style={{ flex: 1, padding: '2rem', overflowY: 'auto' }}>
          
          {activeTab === 'dashboard' && wallet && (
            <div className="animate-fade-in">
              <div className="stats-grid">
                
                {/* Premium Gradient Card */}
                <div className="glass-card" style={{ background: 'linear-gradient(135deg, hsl(263, 70%, 15%), hsl(316, 70%, 15%))', position: 'relative', overflow: 'hidden' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                    <div>
                      <p style={{ fontSize: '0.85rem', textTransform: 'uppercase', tracking: '0.1em', opacity: 0.8 }}>Wallet Balance</p>
                      <h2 style={{ fontSize: '2.5rem', fontWeight: '800', marginTop: '0.5rem' }}>
                        ${wallet.balance.toFixed(2)}
                      </h2>
                      <span style={{ fontSize: '0.75rem', opacity: 0.6 }}>Currency: {wallet.currency}</span>
                    </div>
                    <WalletIcon size={40} style={{ opacity: 0.3 }} />
                  </div>
                  <div style={{ marginTop: '2.5rem', display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', opacity: 0.8 }}>
                    <span>Owner: {currentUser?.name}</span>
                    <span>Status: <strong style={{ color: wallet.status === 'ACTIVE' ? 'hsl(var(--success))' : 'hsl(var(--danger))' }}>{wallet.status}</strong></span>
                  </div>
                </div>

                {/* Daily limit gauge card */}
                <div className="glass-card">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
                    <h3>Daily Limit Control</h3>
                    <Sliders size={20} style={{ color: 'hsl(var(--primary))' }} />
                  </div>
                  <p style={{ color: 'hsl(var(--text-muted))', fontSize: '0.9rem', marginBottom: '0.5rem' }}>
                    Current Limit: <strong style={{ color: 'white' }}>${wallet.dailyLimit.toFixed(2)}</strong>
                  </p>
                  
                  {/* Limit meter */}
                  <div style={{ width: '100%', height: '8px', backgroundColor: 'hsl(var(--card-border))', borderRadius: '4px', overflow: 'hidden', marginBottom: '1.5rem' }}>
                    <div style={{ width: '15%', height: '100%', background: 'linear-gradient(90deg, hsl(var(--primary)), hsl(var(--accent)))' }}></div>
                  </div>

                  <form onSubmit={handleLimitUpdate} style={{ display: 'flex', gap: '0.5rem' }}>
                    <input 
                      type="number" 
                      placeholder="e.g. 5000" 
                      value={limitAmount}
                      onChange={e => setLimitAmount(e.target.value)}
                      required
                    />
                    <button type="submit" className="btn btn-secondary" style={{ padding: '0.75rem' }}>Update</button>
                  </form>
                </div>

                {/* Load funds mock panel */}
                <div className="glass-card">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
                    <h3>Quick Deposit</h3>
                    <Plus size={20} style={{ color: 'hsl(var(--primary))' }} />
                  </div>
                  <p style={{ color: 'hsl(var(--text-muted))', fontSize: '0.9rem', marginBottom: '1rem' }}>
                    Simulate loading wallet funds from a mock card source.
                  </p>
                  <form onSubmit={handleDeposit} style={{ display: 'flex', gap: '0.5rem' }}>
                    <input 
                      type="number" 
                      placeholder="e.g. 200" 
                      value={depositAmount}
                      onChange={e => setDepositAmount(e.target.value)}
                      required
                    />
                    <button type="submit" className="btn btn-primary" style={{ padding: '0.75rem' }}>Deposit</button>
                  </form>
                </div>

              </div>

              {/* Transactions table */}
              <div className="glass-card" style={{ marginTop: '1.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
                  <h3>Transaction Ledger</h3>
                  <button onClick={loadDashboardData} className="btn btn-secondary" style={{ padding: '0.5rem' }}>
                    <RefreshCw size={14} />
                  </button>
                </div>

                <div style={{ overflowX: 'auto' }}>
                  <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.9rem' }}>
                    <thead>
                      <tr style={{ borderBottom: '1px solid hsl(var(--card-border))', color: 'hsl(var(--text-muted))' }}>
                        <th style={{ padding: '1rem 0.5rem' }}>ID / Created</th>
                        <th style={{ padding: '1rem 0.5rem' }}>Type & Method</th>
                        <th style={{ padding: '1rem 0.5rem' }}>Sender/Receiver</th>
                        <th style={{ padding: '1rem 0.5rem', textAlign: 'right' }}>Amount</th>
                        <th style={{ padding: '1rem 0.5rem' }}>Risk Assessment</th>
                        <th style={{ padding: '1rem 0.5rem', textAlign: 'right' }}>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {transactions.length === 0 ? (
                        <tr>
                          <td colSpan={6} style={{ padding: '2rem', textAlign: 'center', color: 'hsl(var(--text-muted))' }}>
                            No transactions executed yet. Click Transfer Funds to start!
                          </td>
                        </tr>
                      ) : (
                        transactions.map(t => {
                          const isSent = t.senderWalletId === wallet.walletId;
                          return (
                            <tr key={t.transactionId} style={{ borderBottom: '1px solid hsl(var(--card-border) / 0.5)' }}>
                              <td style={{ padding: '1rem 0.5rem' }}>
                                <div style={{ fontWeight: '500' }}>{t.transactionId.substring(0, 8)}...</div>
                                <div style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>{new Date(t.createdAt).toLocaleString()}</div>
                              </td>
                              <td style={{ padding: '1rem 0.5rem' }}>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                                  {isSent ? <ArrowUpRight size={14} style={{ color: 'hsl(var(--danger))' }} /> : <ArrowDownLeft size={14} style={{ color: 'hsl(var(--success))' }} />}
                                  <span style={{ fontWeight: '600' }}>{isSent ? 'Sent' : 'Received'}</span>
                                </div>
                                <div style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>Method: {t.paymentMethod}</div>
                              </td>
                              <td style={{ padding: '1rem 0.5rem' }}>
                                {t.merchantBusinessName ? (
                                  <div>
                                    <span className="badge badge-success" style={{ fontSize: '0.65rem', marginBottom: '0.15rem' }}>Merchant</span>
                                    <div>{t.merchantBusinessName}</div>
                                  </div>
                                ) : (
                                  <div>
                                    <div>{isSent ? (t.receiverEmail || 'Deposit/Load') : (t.senderEmail || 'Deposit')}</div>
                                    <div style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>
                                      {isSent ? `Wallet ID: ${t.receiverWalletId || 'N/A'}` : `Wallet ID: ${t.senderWalletId || 'N/A'}`}
                                    </div>
                                  </div>
                                )}
                              </td>
                              <td style={{ padding: '1rem 0.5rem', textAlign: 'right', fontWeight: '700', color: isSent ? 'hsl(var(--danger))' : 'hsl(var(--success))' }}>
                                {isSent ? '-' : '+'}${t.amount.toFixed(2)}
                              </td>
                              <td style={{ padding: '1rem 0.5rem' }}>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                                  <div style={{ width: '60px', height: '6px', backgroundColor: 'hsl(var(--card-border))', borderRadius: '3px', overflow: 'hidden' }}>
                                    <div style={{ 
                                      width: `${(t.riskScore || 0) * 100}%`, 
                                      height: '100%', 
                                      backgroundColor: (t.riskScore || 0) > 0.7 ? 'hsl(var(--danger))' : ((t.riskScore || 0) > 0.4 ? 'hsl(var(--warning))' : 'hsl(var(--success))')
                                    }}></div>
                                  </div>
                                  <span style={{ fontSize: '0.8rem', fontWeight: '600' }}>{(t.riskScore || 0).toFixed(2)}</span>
                                </div>
                              </td>
                              <td style={{ padding: '1rem 0.5rem', textAlign: 'right' }}>
                                <span className={`badge ${t.status === 'SUCCESS' ? 'badge-success' : (t.status === 'FAILED' ? 'badge-danger' : 'badge-warning')}`}>
                                  {t.status}
                                </span>
                              </td>
                            </tr>
                          );
                        })
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {activeTab === 'transfers' && (
            <div className="animate-fade-in" style={{ maxWidth: '640px', margin: '0 auto' }}>
              <div className="glass-card">
                <h2 style={{ marginBottom: '1.5rem' }}>Transfer Assets</h2>

                {paymentStatus && (
                  <div className={`alert ${paymentStatus === 'success' ? 'alert-success' : (paymentStatus === 'error' ? 'alert-danger' : '')}`} style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      {paymentStatus === 'success' && <CheckCircle2 style={{ color: 'hsl(var(--success))' }} />}
                      {paymentStatus === 'error' && <XCircle style={{ color: 'hsl(var(--danger))' }} />}
                      {paymentStatus === 'pending' && <RefreshCw className="animate-spin" />}
                      <span style={{ fontWeight: '600' }}>
                        {paymentStatus === 'success' ? 'Transaction Authorized' : (paymentStatus === 'error' ? 'Transaction Declined' : 'Evaluating agents pipeline...')}
                      </span>
                    </div>
                    <p style={{ margin: 0, fontSize: '0.9rem' }}>{paymentMessage}</p>
                    
                    {lastAssessedRisk !== null && (
                      <div style={{ marginTop: '0.5rem', padding: '0.5rem', borderRadius: '6px', backgroundColor: 'rgba(0,0,0,0.2)', fontSize: '0.8rem' }}>
                        <div style={{ display: 'flex', alignItems: 'center', justifyBetween: 'space-between', gap: '1rem' }}>
                          <span style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                            <ShieldCheck size={14} style={{ color: 'hsl(var(--success))' }} /> Risk Score Evaluated:
                          </span>
                          <strong style={{ 
                            color: lastAssessedRisk > 0.7 ? 'hsl(var(--danger))' : (lastAssessedRisk > 0.4 ? 'hsl(var(--warning))' : 'hsl(var(--success))')
                          }}>
                            {(lastAssessedRisk).toFixed(2)}
                          </strong>
                        </div>
                      </div>
                    )}
                  </div>
                )}

                {/* Transfer Strategy selectors */}
                <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', backgroundColor: 'hsl(var(--card-border) / 0.5)', padding: '4px', borderRadius: '10px' }}>
                  {['UPI', 'WALLET', 'CARD'].map(method => (
                    <button 
                      key={method} 
                      type="button"
                      onClick={() => {
                        setPaymentMethod(method);
                        setPayMerchantId('');
                      }}
                      className={`btn ${paymentMethod === method ? 'btn-primary' : 'btn-secondary'}`}
                      style={{ flex: 1, padding: '0.5rem 1rem', fontSize: '0.9rem' }}
                    >
                      {method === 'CARD' ? <CreditCard size={16} /> : (method === 'UPI' ? <Send size={16} /> : <WalletIcon size={16} />)}
                      {method} Strategy
                    </button>
                  ))}
                </div>

                <form onSubmit={handlePaymentSubmit}>
                  {/* Strategy parameters */}
                  {paymentMethod === 'UPI' && (
                    <div style={{ marginBottom: '1.25rem' }}>
                      <label htmlFor="payUpiId">UPI Identifier (VPA)</label>
                      <input 
                        id="payUpiId"
                        type="text" 
                        placeholder="merchant@upi or user@vpa" 
                        value={payUpiId}
                        onChange={e => setPayUpiId(e.target.value)}
                        required
                      />
                      <p style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))', marginTop: '0.25rem' }}>
                        Type the recipient UPI address. Tip: Quick-fill UPI from the Merchants tab!
                      </p>
                    </div>
                  )}

                  {paymentMethod === 'WALLET' && (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem', marginBottom: '1.25rem' }}>
                      <div>
                        <label htmlFor="payEmail">Recipient Email</label>
                        <input 
                          id="payEmail"
                          type="email" 
                          placeholder="receiver@example.com" 
                          value={payEmail}
                          onChange={e => {
                            setPayEmail(e.target.value);
                            setPayWalletId('');
                          }}
                        />
                      </div>
                      <div style={{ textAlign: 'center', color: 'hsl(var(--text-muted))', fontSize: '0.85rem' }}>— OR —</div>
                      <div>
                        <label htmlFor="payWalletId">Recipient Wallet ID</label>
                        <input 
                          id="payWalletId"
                          type="number" 
                          placeholder="e.g. 2" 
                          value={payWalletId}
                          onChange={e => {
                            setPayWalletId(e.target.value);
                            setPayEmail('');
                          }}
                        />
                      </div>
                    </div>
                  )}

                  {paymentMethod === 'CARD' && (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem', marginBottom: '1.25rem' }}>
                      <div>
                        <label htmlFor="selectedGateway">Third-Party Gateway Adapter</label>
                        <select 
                          id="selectedGateway"
                          value={selectedGateway} 
                          onChange={e => setSelectedGateway(e.target.value)}
                        >
                          <option value="STRIPE">Stripe Adapter</option>
                          <option value="PAYPAL">PayPal Adapter</option>
                        </select>
                      </div>
                      <div>
                        <label htmlFor="cardNumber">Mock Card Number</label>
                        <input 
                          id="cardNumber"
                          type="text" 
                          placeholder="4111 2222 3333 4444" 
                          value={cardNumber}
                          onChange={e => setCardNumber(e.target.value)}
                          required
                        />
                        <p style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))', marginTop: '0.25rem' }}>
                          Tip: Enter cards starting with <strong style={{ color: 'hsl(var(--danger))' }}>9999</strong> to trigger high-risk fraud block simulation!
                        </p>
                      </div>
                      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                        <div>
                          <label htmlFor="cardExpiry">Expiration Date</label>
                          <input 
                            id="cardExpiry"
                            type="text" 
                            placeholder="MM/YY" 
                            value={cardExpiry}
                            onChange={e => setCardExpiry(e.target.value)}
                            required
                          />
                        </div>
                        <div>
                          <label htmlFor="cardCvv">CVV Code</label>
                          <input 
                            id="cardCvv"
                            type="password" 
                            placeholder="•••" 
                            maxLength={3}
                            value={cardCvv}
                            onChange={e => setCardCvv(e.target.value)}
                            required
                          />
                        </div>
                      </div>
                    </div>
                  )}

                  <div style={{ marginBottom: '1.5rem' }}>
                    <label htmlFor="payAmount">Transaction Amount ($)</label>
                    <input 
                      id="payAmount"
                      type="number" 
                      placeholder="0.00" 
                      step="0.01"
                      value={payAmount}
                      onChange={e => setPayAmount(e.target.value)}
                      required
                    />
                    <p style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))', marginTop: '0.25rem' }}>
                      Amounts larger than <strong style={{ color: 'hsl(var(--danger))' }}>$4000.00</strong> will be flagged as high-risk by the Fraud Agent and blocked.
                    </p>
                  </div>

                  <button type="submit" className="btn btn-primary" style={{ width: '100%', padding: '0.85rem' }}>
                    <ShieldCheck size={18} />
                    Confirm & Authorize Payment
                  </button>
                </form>
              </div>
            </div>
          )}

          {activeTab === 'ai' && (
            <div className="animate-fade-in" style={{ maxWidth: '720px', margin: '0 auto' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
                <div>
                  <h2>AI Insight Reports</h2>
                  <p style={{ color: 'hsl(var(--text-muted))', fontSize: '0.9rem' }}>Powered by HazyWallet Multi-Agent Systems</p>
                </div>
                <button 
                  onClick={triggerAIReport} 
                  disabled={aiLoading}
                  className="btn btn-primary"
                >
                  <Sparkles size={16} />
                  {aiLoading ? 'Running Agents...' : 'Run Audit Pipeline'}
                </button>
              </div>

              {/* Reports list */}
              {aiReports.length === 0 ? (
                <div className="glass-card" style={{ textAlign: 'center', padding: '3rem 2rem' }}>
                  <Brain size={48} style={{ color: 'hsl(var(--primary))', opacity: 0.5, marginBottom: '1rem' }} />
                  <h3>No Reports Generated</h3>
                  <p style={{ color: 'hsl(var(--text-muted))', margin: '0.5rem 0 1.5rem 0' }}>
                    Request your first weekly report to let the Budget, Recommendation, and Customer Support agents analyze your wallet profiles.
                  </p>
                  <button onClick={triggerAIReport} disabled={aiLoading} className="btn btn-primary">
                    Generate First Audit
                  </button>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
                  {aiReports.map(report => (
                    <div key={report.id} className="glass-card" style={{ padding: '2rem' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid hsl(var(--card-border))', paddingBottom: '1rem', marginBottom: '1.5rem' }}>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                          <Calendar size={16} style={{ color: 'hsl(var(--primary))' }} />
                          <h4 style={{ margin: 0 }}>Report ID: #{report.id} ({report.type})</h4>
                        </div>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                          <span style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>
                            {new Date(report.createdAt).toLocaleDateString()}
                          </span>
                          <span className={`badge ${report.riskLevel === 'LOW' ? 'badge-success' : (report.riskLevel === 'MEDIUM' ? 'badge-warning' : 'badge-danger')}`}>
                            Risk: {report.riskLevel}
                          </span>
                        </div>
                      </div>
                      <div style={{ fontSize: '0.925rem', whiteSpace: 'pre-line', lineHeight: '1.6' }}>
                        {report.summary}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'merchants' && (
            <div className="animate-fade-in" style={{ display: 'grid', gridTemplateColumns: '1fr', gap: '2rem' }}>
              
              {/* Form to create merchant */}
              <div className="glass-card" style={{ maxWidth: '500px' }}>
                <h3>Register Merchant Account</h3>
                <p style={{ color: 'hsl(var(--text-muted))', fontSize: '0.85rem', marginBottom: '1.25rem' }}>
                  Register a business profile to get a virtual UPI identifier.
                </p>
                <form onSubmit={handleRegisterMerchant}>
                  <div style={{ marginBottom: '1rem' }}>
                    <label htmlFor="merchantName">Business Name</label>
                    <input 
                      id="merchantName"
                      type="text" 
                      placeholder="e.g. Amazon Cloud Inc" 
                      value={merchantName}
                      onChange={e => setMerchantName(e.target.value)}
                      required 
                    />
                  </div>
                  <div style={{ marginBottom: '1rem' }}>
                    <label htmlFor="merchantUpi">UPI ID (VPA)</label>
                    <input 
                      id="merchantUpi"
                      type="text" 
                      placeholder="business@upi" 
                      value={merchantUpi}
                      onChange={e => setMerchantUpi(e.target.value)}
                      required 
                    />
                  </div>
                  <div style={{ marginBottom: '1.5rem' }}>
                    <label htmlFor="merchantCategory">Business Category</label>
                    <select 
                      id="merchantCategory"
                      value={merchantCategory} 
                      onChange={e => setMerchantCategory(e.target.value)}
                    >
                      <option value="Shopping">Shopping / Retail</option>
                      <option value="Food">Food / Restaurants</option>
                      <option value="Utilities">Utilities / Bills</option>
                      <option value="Tech">Technology / Software</option>
                    </select>
                  </div>
                  <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                    Register Merchant
                  </button>
                </form>
              </div>

              {/* List of active merchants */}
              <div className="glass-card">
                <h3>Partner Merchants</h3>
                <p style={{ color: 'hsl(var(--text-muted))', fontSize: '0.85rem', marginBottom: '1.5rem' }}>
                  Pay these partners directly using UPI strategy.
                </p>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1rem' }}>
                  {merchants.length === 0 ? (
                    <p style={{ gridColumn: '1/-1', color: 'hsl(var(--text-muted))', textAlign: 'center' }}>No merchants registered yet.</p>
                  ) : (
                    merchants.map(m => (
                      <div key={m.merchantId} className="glass-card" style={{ padding: '1rem 1.25rem', display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: '1rem' }}>
                        <div>
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                            <h4 style={{ margin: 0 }}>{m.businessName}</h4>
                            <span className="badge badge-success" style={{ fontSize: '0.65rem' }}>{m.category}</span>
                          </div>
                          <span style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>Owner: {m.ownerName}</span>
                          <div style={{ fontSize: '0.8rem', marginTop: '0.25rem', color: 'hsl(var(--text-muted))' }}>UPI: <strong style={{ color: 'hsl(var(--primary))' }}>{m.upiId}</strong></div>
                        </div>
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                          <span style={{ display: 'flex', alignItems: 'center', gap: '2px', fontSize: '0.8rem', color: 'hsl(var(--warning))' }}>
                            <Star size={14} fill="hsl(var(--warning))" /> {m.rating.toFixed(1)}
                          </span>
                          <button 
                            onClick={() => {
                              setPaymentMethod('UPI');
                              setPayUpiId(m.upiId);
                              setPayMerchantId(m.merchantId);
                              setActiveTab('transfers');
                            }}
                            className="btn btn-primary" 
                            style={{ padding: '0.35rem 0.75rem', fontSize: '0.75rem' }}
                          >
                            Pay Business
                          </button>
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </div>

            </div>
          )}

        </main>
      </div>

    </div>
  );
}
