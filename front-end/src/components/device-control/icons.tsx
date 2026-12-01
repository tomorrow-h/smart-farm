function DownIcon({className} : {className : string})
{
	/* https://allsvgicons.com/pack/formkit/#down */
	return <svg className={className} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 7"><title>down</title><path fill="currentColor" d="M8 6.5a.47.47 0 0 1-.35-.15l-4.5-4.5c-.2-.2-.2-.51 0-.71s.51-.2.71 0l4.15 4.15l4.14-4.14c.2-.2.51-.2.71 0s.2.51 0 .71l-4.5 4.5c-.1.1-.23.15-.35.15Z"/></svg>;
}

function ListIcon({className} : {className : string})
{
	/* https://allsvgicons.com/pack/material-symbols/#list */
	return <svg className={className} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><title>list</title><path fill="currentColor" d="M7 9V7h14v2zm0 4v-2h14v2zm0 4v-2h14v2zM4 9q-.425 0-.712-.288T3 8t.288-.712T4 7t.713.288T5 8t-.288.713T4 9m0 4q-.425 0-.712-.288T3 12t.288-.712T4 11t.713.288T5 12t-.288.713T4 13m0 4q-.425 0-.712-.288T3 16t.288-.712T4 15t.713.288T5 16t-.288.713T4 17"/></svg>;
}

function WorkItemIcon({className} : {className : string})
{
	/* https://allsvgicons.com/pack/fluent-mdl2/#work-item */
	return <svg className={className} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 2048 2048"><title>work-item</title><path fill="currentColor" d="m1155 1920l128 128H256V256h512q0-53 20-99t55-82t81-55t100-20q53 0 99 20t82 55t55 81t20 100h512v1027l-128 128V384h-128v256H512V384H384v1536zM640 384v128h768V384h-256V256q0-27-10-50t-27-40t-41-28t-50-10q-27 0-50 10t-40 27t-28 41t-10 50v128zm1389 1069l-557 558l-269-270l90-90l179 178l467-466z"/></svg>;
}

function InfoIcon({className} : {className : string})
{
	/* https://allsvgicons.com/pack/material-symbols/#info-outline */
	return <svg className={className} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><title>info-outline</title><path fill="currentColor" d="M11 17h2v-6h-2zm1.713-8.287Q13 8.425 13 8t-.288-.712T12 7t-.712.288T11 8t.288.713T12 9t.713-.288M12 22q-2.075 0-3.9-.788t-3.175-2.137T2.788 15.9T2 12t.788-3.9t2.137-3.175T8.1 2.788T12 2t3.9.788t3.175 2.137T21.213 8.1T22 12t-.788 3.9t-2.137 3.175t-3.175 2.138T12 22m0-2q3.35 0 5.675-2.325T20 12t-2.325-5.675T12 4T6.325 6.325T4 12t2.325 5.675T12 20m0-8"/></svg>;
}

function PencilIcon({className} : {className : string})
{
	/* https://allsvgicons.com/pack/mdi/#pencil */
	return <svg className={className} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><title>pencil</title><path fill="currentColor" d="M20.71 7.04c.39-.39.39-1.04 0-1.41l-2.34-2.34c-.37-.39-1.02-.39-1.41 0l-1.84 1.83l3.75 3.75M3 17.25V21h3.75L17.81 9.93l-3.75-3.75z"/></svg>;
}

function GearIcon({className} : {className : string})
{
	/* https://allsvgicons.com/pack/mdi/#gear */
	return <svg className={className} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><title>gear</title><path fill="currentColor" d="M12 15.5A3.5 3.5 0 0 1 8.5 12A3.5 3.5 0 0 1 12 8.5a3.5 3.5 0 0 1 3.5 3.5a3.5 3.5 0 0 1-3.5 3.5m7.43-2.53c.04-.32.07-.64.07-.97s-.03-.66-.07-1l2.11-1.63c.19-.15.24-.42.12-.64l-2-3.46c-.12-.22-.39-.31-.61-.22l-2.49 1c-.52-.39-1.06-.73-1.69-.98l-.37-2.65A.506.506 0 0 0 14 2h-4c-.25 0-.46.18-.5.42l-.37 2.65c-.63.25-1.17.59-1.69.98l-2.49-1c-.22-.09-.49 0-.61.22l-2 3.46c-.13.22-.07.49.12.64L4.57 11c-.04.34-.07.67-.07 1s.03.65.07.97l-2.11 1.66c-.19.15-.25.42-.12.64l2 3.46c.12.22.39.3.61.22l2.49-1.01c.52.4 1.06.74 1.69.99l.37 2.65c.04.24.25.42.5.42h4c.25 0 .46-.18.5-.42l.37-2.65c.63-.26 1.17-.59 1.69-.99l2.49 1.01c.22.08.49 0 .61-.22l2-3.46c.12-.22.07-.49-.12-.64z"/></svg>;
}


export { DownIcon, ListIcon, WorkItemIcon, InfoIcon, PencilIcon, GearIcon };
