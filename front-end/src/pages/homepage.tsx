import "@/components/styles/form.css";

function Homepage() {
	return (
		<div className="c-form-container">
			<form className="c-form">
				<label htmlFor="username">Username</label>
				<input
					type="text"
					id="username"
					name="username"
					placeholder="Username"
				/>
				<label htmlFor="password">Password</label>
				<input
					type="text"
					id="password"
					name="password"
					placeholder="Password"
				/>
				<button type="submit">Submit</button>
			</form>
		</div>
	);
}

export default Homepage;
