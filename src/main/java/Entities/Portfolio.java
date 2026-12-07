
package Entities;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class Portfolio {

    private final UUID portfolioId;
    private String portfolioName;
    private final LocalDateTime dateCreated;
    private BigDecimal cashBalance;
    private BigDecimal portfolioValue; // latest known value (so updated upon view not constant)
    private final Map<String, Position> positions; // positions in portfolio
    private final List<Order> orders; // orders in portfolio
    private final List<Transaction> transactions; // Transaction history
    private final NavigableMap<LocalDate, PortfolioSnapshot> dailySnapshots; //history
    private List<CashTransaction> cashTransactions = new ArrayList<>();
    private BigDecimal externalCashFlowSinceLastSnapshot = BigDecimal.ZERO;

    // Constructors
    public Portfolio() {
        // This is for empty portfolio initialization
        this("New Portfolio", BigDecimal.ZERO);
    }

    public Portfolio(String portfolioName) {
        this(portfolioName, BigDecimal.ZERO);
    }

    public Portfolio(BigDecimal initialCash) {
        this("New Portfolio", initialCash);
    }

    public Portfolio(String portfolioName, BigDecimal initialCash) {
        // Setting both name and initial cash
        if (portfolioName == null || portfolioName.isBlank()) {
            throw new IllegalArgumentException("Portfolio name cannot be empty.");
        }
        Objects.requireNonNull(initialCash, "Initial cash cannot be null.");
        if (initialCash.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial cash cannot be negative.");
        }

        this.portfolioId = UUID.randomUUID();
        this.portfolioName = portfolioName;
        this.dateCreated = LocalDateTime.now();
        this.cashBalance = initialCash;
        this.portfolioValue = initialCash;
        this.positions = new HashMap<>();
        this.orders = new ArrayList<>();
        this.transactions = new ArrayList<>();
        this.cashTransactions = new ArrayList<>();
        this.dailySnapshots = new TreeMap<>();
    }

    // Copy method
    private Portfolio(Portfolio other) {
        this.portfolioId = other.portfolioId;
        this.portfolioName = other.portfolioName;
        this.dateCreated = other.dateCreated;
        this.cashBalance = other.cashBalance;
        this.portfolioValue = other.portfolioValue;

        this.positions = new HashMap<>(other.positions);
        this.orders = new ArrayList<>(other.orders);
        this.transactions = new ArrayList<>(other.transactions);
        this.dailySnapshots = new TreeMap<>(other.dailySnapshots);
        this.cashTransactions = new ArrayList<>(other.getCashTransactions());
        this.externalCashFlowSinceLastSnapshot = other.externalCashFlowSinceLastSnapshot;
    }

    public Portfolio copy() {
        return new Portfolio(this);
    }

    // Getters

    public List<CashTransaction> getCashTransactions() {
        if (cashTransactions == null) {
            cashTransactions = new ArrayList<>();
        }

        return Collections.unmodifiableList(
                new ArrayList<>(cashTransactions)
        );
    }

    public void addCashTransaction(CashTransaction transaction) {
        Objects.requireNonNull(transaction, "Cash transaction cannot be null.");

        if (cashTransactions == null) {
            cashTransactions = new ArrayList<>();
        }

        cashTransactions.add(transaction);
    }

    public UUID getPortfolioId() {
        /*
        Return the ID of this portfolio
        */
        return this.portfolioId;
    }

    public String getPortfolioName() {
        /*
        Return the name of this portfolio
        */
        return this.portfolioName;
    }

    public LocalDateTime getDateCreated() {
        /*
        Return dateCreated of this portfolio
        */
        return this.dateCreated;
    }

    public BigDecimal getCashBalance() {
        /*
        Return current cashBalance of this portfolio
        */
        return this.cashBalance;
    }

    public BigDecimal getPortfolioValue() {
        /*
        Return current value of this portfolio
        */
        return this.portfolioValue;
    }

    public Duration getTimeElapsed() {
        /*
        Return total time portfolio has been active for
        */
        return Duration.between(this.dateCreated, LocalDateTime.now());
    }

    public Map<String, Position> getPositions() {
        /*
        Return all portfolio positions
        */
        return Collections.unmodifiableMap(new HashMap<>(positions)); // Prevent modification of positions
    }

    public List<Order> getOrders() {
        /*
        Return all portfolio orders
        */
        return Collections.unmodifiableList(new ArrayList<>(orders));
    }

    public int numStocksPerCompany(String company) {
        /*
        Return the number of stocks of a current company
         */
        int i = 0;
        for (Order order : this.orders) {
            if (Objects.equals(order.getCompany(), company.toLowerCase(Locale.ROOT))) {
                i += order.getFilledQuantity();
            }
        }
        return i;
    }

    public int getSharesHeld(String company) {
        return getPosition(company.toUpperCase(Locale.ROOT)).map(Position::getQuantity).orElse(0);
    }

    public List<Transaction> getTransactions() {
        /*
        Return all portfolio transactions
        */
        return Collections.unmodifiableList(new ArrayList<>(transactions));
    }

    public NavigableMap<LocalDate, PortfolioSnapshot> getDailySnapshots() {
        /*
        Return daily performance of portfolio for all history
        */
        return Collections.unmodifiableNavigableMap(new TreeMap<>(dailySnapshots)); // Treemap for speed balance
    }

    public int getNumPositions() {
        /*
        Return number of positions of this portfolio
        */
        return this.positions.size();
    }

    public int getNumOrders() {
        /*
        Return number of orders of this portfolio
        */
        return this.orders.size();
    }

    public int getNumTransactions() {
        /*
        Return number of transactions of this portfolio
        */
        return this.transactions.size();
    }

    public BigDecimal getExternalCashFlowSinceLastSnapshot() {
        /*
        Return external cash flow since yesterday/last snapshot
         */
        return this.externalCashFlowSinceLastSnapshot;
    }

    // Portfolio management
    public void setPortfolioName(String portfolioName) {
        /*
        Set portfolio name to portfolioName
        */
        if (portfolioName == null || portfolioName.isBlank()) {
            throw new IllegalArgumentException("Portfolio name cannot be empty.");
        }
        this.portfolioName = portfolioName;
    }

    public void updatePortfolioValue(BigDecimal newValue) {
        /*
        Update value of portfolio to newValue
        */
        Objects.requireNonNull(newValue, "Portfolio value cannot be null.");
        this.portfolioValue = newValue;
    }

    public void applyCashFlow(BigDecimal cashFlow) {
        /*
        Add value of cashBalance by cashFlow
        NOTE: This is used for stuff like if you sell a stock then you use this and updatePortfolioValue
        */
        Objects.requireNonNull(cashFlow, "Cash flow cannot be null.");
        this.cashBalance = this.cashBalance.add(cashFlow);
    }

    public void depositCash(BigDecimal amount) {
        /*
        Add cash to portfolio by amount
         */
        validatePositiveAmount(amount);

        cashBalance = cashBalance.add(amount);
        portfolioValue = portfolioValue.add(amount);

        externalCashFlowSinceLastSnapshot =
                externalCashFlowSinceLastSnapshot.add(amount);

        addCashTransaction(
                new CashTransaction(CashTransactionType.DEPOSIT, amount)
        );
    }

    public void withdrawCash(BigDecimal amount) {
        /*
        Withdraw cash from portfolio by amount
        */
        validatePositiveAmount(amount);

        if (cashBalance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient cash balance.");
        }

        cashBalance = cashBalance.subtract(amount);
        portfolioValue = portfolioValue.subtract(amount);

        externalCashFlowSinceLastSnapshot =
                externalCashFlowSinceLastSnapshot.subtract(amount);

        addCashTransaction(
                new CashTransaction(CashTransactionType.WITHDRAWAL, amount)
        );
    }

    // TODO: Add orders and positions to transaction history the moment they are created and stuff

    public void addPosition(String instrumentId, Position position) {
        /*
        Add a new position to portfolio
        */
        validateInstrumentId(instrumentId);
        Objects.requireNonNull(position, "Position cannot be null.");
        if (positions.containsKey(instrumentId)) {
            throw new IllegalArgumentException("A position for this instrument already exists.");
        }
        positions.put(instrumentId, position);
    }

    public void updatePosition(String instrumentId, Position position) {
        /*
        Updates a position in portfolio
        */
        validateInstrumentId(instrumentId);
        Objects.requireNonNull(position, "Position cannot be null.");
        if (!this.positions.containsKey(instrumentId)) {
            throw new IllegalArgumentException("Position does not exist.");
        }
        this.positions.put(instrumentId, position);
    }

    public Optional<Position> getPosition(String instrumentId) {
        /*
        Return positions within portfolio
        */
        validateInstrumentId(instrumentId);
        return Optional.ofNullable(this.positions.get(instrumentId)); // position may not exist
    }

    public Optional<Position> removePosition(String instrumentId) {
        /*
        Remove position in portfolio
        */
        validateInstrumentId(instrumentId);
        return Optional.ofNullable(this.positions.remove(instrumentId)); // position may not exist
    }


    // Order management

    public void addOrder(Order order) {
        /*
        Add order to portfolio
        */
        Objects.requireNonNull(order, "Order cannot be null.");
        orders.add(order);
    }

    public boolean tryPlaceBuyOrder(Order order) {
        BigDecimal price = order.getPrice();
        if (!order.isBuy() || order.isFilled() || price == null || price.signum() <= 0) {
            return false;
        }

        BigDecimal reservation = price.multiply(BigDecimal.valueOf(order.getRemainingQuantity()));
        if (cashBalance.compareTo(reservation) < 0) {
            return false;
        }

        order.setReservedCash(reservation);
        addOrder(order);
        applyCashFlow(reservation.negate());
        return true;
    }

    public Optional<Transaction> tryFillOrder(Order order, BigDecimal marketPrice) {
        if (order.isFilled() || marketPrice == null || marketPrice.signum() <= 0
                || !order.canExecuteAt(marketPrice)) {
            return Optional.empty();
        }

        int orderIndex = orders.indexOf(order);
        if (orderIndex < 0) {
            return Optional.empty();
        }

        String company = order.getCompany().toUpperCase(Locale.ROOT);
        int quantity = order.getRemainingQuantity();
        int sharesHeld = getSharesHeld(company);
        long sharesAfterFill = sharesHeld;
        if (order.isBuy()) {
            sharesAfterFill += quantity;
        } else {
            sharesAfterFill -= quantity;
        }
        if (sharesAfterFill < 0 || sharesAfterFill > Integer.MAX_VALUE) {
            return Optional.empty();
        }

        Transaction transaction = new Transaction(LocalDateTime.now(), company, order.getBuyOrSell(), quantity, marketPrice, BigDecimal.ZERO);
        BigDecimal cashFlow = transaction.getCashFlow().add(order.getReservedCash());
        if (order.isBuy() && cashBalance.compareTo(cashFlow.negate()) < 0) {
            return Optional.empty();
        }

        Position updatedPosition = null;
        if (sharesAfterFill > 0) {
            Position existingPosition = positions.get(company);
            double averagePrice = marketPrice.doubleValue();
            if (existingPosition != null) {
                averagePrice = existingPosition.getAveragePrice();
                if (order.isBuy()) {
                    averagePrice = averagePrice * (sharesHeld / (double) sharesAfterFill)
                            + marketPrice.doubleValue() * (quantity / (double) sharesAfterFill);
                }
            }
            if (!Double.isFinite(averagePrice) || averagePrice <= 0) {
                return Optional.empty();
            }
            updatedPosition = new Position(company, PositionSide.LONG, (int) sharesAfterFill, averagePrice);
        }

        Order filledOrder = order.copy();
        filledOrder.fill(quantity);
        filledOrder.setReservedCash(BigDecimal.ZERO);
        orders.set(orderIndex, filledOrder);
        if (updatedPosition == null) {
            positions.remove(company);
        } else {
            positions.put(company, updatedPosition);
        }
        applyCashFlow(cashFlow);
        addTransaction(transaction);
        return Optional.of(transaction);
    }

    public String orderHistory() {
        /*
        Return complete order history
        */
        return this.orders.toString();
    }


    // Transaction management

    public void addTransaction(Transaction transaction) {
        /*
        Add transaction to portfolio's transaction history
        */
        Objects.requireNonNull(transaction, "Transaction cannot be null.");
        this.transactions.add(transaction);
    }

    // Historical performance
    public void recordSnapshot(
            LocalDate date,
            PortfolioSnapshot snapshot
    ) {
        /*
        Record snapshot of portfolio
         */
        Objects.requireNonNull(date);
        Objects.requireNonNull(snapshot);
        dailySnapshots.put(date, snapshot);
    }

    public Optional<PortfolioSnapshot> getSnapshot(LocalDate date) {
        /*
        Return a snapshot of portfolio
        */
        Objects.requireNonNull(date, "Date cannot be null.");
        return Optional.ofNullable(dailySnapshots.get(date));
    }

    public Optional<PortfolioSnapshot> getLatestSnapshot() {
        /*
        Return lastest snapshot of portfolio
        */
        if (dailySnapshots.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(dailySnapshots.lastEntry().getValue());
    }

    public NavigableMap<LocalDate, PortfolioSnapshot> getSnapshotsBetween(
            LocalDate startDate, LocalDate endDate) {
        /*
        Return snapshots between startDate and endDate
        */
        Objects.requireNonNull(startDate, "Start date cannot be null.");
        Objects.requireNonNull(endDate, "End date cannot be null.");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }
        return Collections.unmodifiableNavigableMap(
                new TreeMap<>(dailySnapshots.subMap(startDate, true, endDate, true)));
    }


    // Helpers
    private void validatePositiveAmount(BigDecimal amount) {
        /*
        Throw exception if amount is not positive or zero
        */
        Objects.requireNonNull(amount, "Amount cannot be null.");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    private void validateInstrumentId(String instrumentId) {
        /*
        Throw exception if instrumentID is null or blank
        */
        if (instrumentId == null || instrumentId.isBlank()) {
            throw new IllegalArgumentException("Instrument ID cannot be empty.");
        }
    }


    // Object methods
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Portfolio)) {
            return false;
        }

        Portfolio other = (Portfolio) obj;
        return portfolioId.equals(other.portfolioId);
    }

    @Override
    public int hashCode() {
        return portfolioId.hashCode();
    }

    @Override
    public String toString() {
        return "Portfolio{" +
                "portfolioId=" + portfolioId +
                ", portfolioName='" + portfolioName + '\'' +
                ", dateCreated=" + dateCreated +
                ", cashBalance=" + cashBalance +
                ", portfolioValue=" + portfolioValue +
                ", numPositions=" + positions.size() +
                ", numOrders=" + orders.size() +
                ", numTransactions=" + transactions.size() +
                '}';
    }
}
