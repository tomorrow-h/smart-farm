const usernamePattern = /^[A-Za-z0-9_]{3,50}$/;
const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[A-Za-z\d]{8,50}$/;
const emailPattern = /^[A-Za-z0-9._]+@[A-Za-z0-9.]+\.[A-Za-z]{2,}$/;

export function validateEmail(email: string): boolean {
	return emailPattern.test(email);
}

export function validateCreateUser(username: string, password: string, email: string): string | null {
	if (!usernamePattern.test(username)) {
		return "Tên đăng nhập phải có 3–50 ký tự, chỉ gồm chữ cái, số hoặc dấu gạch dưới (_).";
	}

	if (!passwordPattern.test(password)) {
		return "Mật khẩu phải có 8–50 ký tự, gồm chữ hoa, chữ thường và số; không dùng ký tự đặc biệt hoặc chữ có dấu.";
	}

	if (!validateEmail(email)) {
		return "Email không đúng định dạng được backend hỗ trợ.";
	}

	return null;
}
