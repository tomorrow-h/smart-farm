import { BrowserRouter } from "react-router-dom";
import { AuthProvider } from "@/hook/auth-provider";
import AppRoutes from "@/routes/AppRoutes";
import { NoticeProvider } from "@/components/notice/notice-provider";
import { AlertProvider } from "@/components/alerts/alert-provider";
import "@/index.css";
import "@/theme.css";
import "@/dashboard.css";

function App() {
	return (
		<BrowserRouter>
			<AuthProvider>
				<NoticeProvider>
					<AlertProvider><AppRoutes /></AlertProvider>
				</NoticeProvider>
			</AuthProvider>
		</BrowserRouter>
	);
}

export default App;
