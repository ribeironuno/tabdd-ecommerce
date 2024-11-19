class User {
    constructor(email, role, token) {
        this.email = email;
        this.role = role;
        this.token = token;
    }

    isBackoffice() {
        return this.role === 'backoffice';
    }

    isCustomer() {
        return this.role === 'customer';
    }
}

export default User;
