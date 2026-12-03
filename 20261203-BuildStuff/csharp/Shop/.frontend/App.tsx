// Copyright (c) Cratis. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

import { AllOrders } from '../Orders/OrderDetails/OrderReadModel';

function App() {
    const [orders] = AllOrders.use();

    return (
        <div className='panel' style={{ margin: '2rem', padding: '1rem' }}>
            <h1>Orders</h1>
            <ul>
                {orders.data.map(order => (
                    <li key={order.id.toString()}>
                        {order.status} - {order.total.toString()}
                    </li>
                ))}
            </ul>
        </div>
    );
}

export default App;
