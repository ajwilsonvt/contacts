// Thin wrapper over the REST API. Every call resolves with response data and
// rejects with the server's ApiError body (or a generic one if unreachable).
(function () {
    'use strict';

    angular.module('contactsApp').factory('ContactsApi', ['$http', '$q', function ($http, $q) {
        function data(response) {
            return response.data;
        }

        function failure(response) {
            var body = response && response.data;
            if (body && body.message) {
                return $q.reject(body);
            }
            return $q.reject({ message: 'The server could not be reached. Check that it is running and try again.', fieldErrors: [] });
        }

        return {
            list: function (query) {
                return $http.get('/api/contacts', { params: { q: query || undefined } }).then(data, failure);
            },
            get: function (id) {
                return $http.get('/api/contacts/' + id).then(data, failure);
            },
            create: function (contact) {
                return $http.post('/api/contacts', contact).then(data, failure);
            },
            update: function (id, contact) {
                return $http.put('/api/contacts/' + id, contact).then(data, failure);
            },
            remove: function (id) {
                return $http['delete']('/api/contacts/' + id).then(data, failure);
            },
            duplicates: function () {
                return $http.get('/api/duplicates').then(data, failure);
            },
            dismiss: function (firstId, secondId) {
                return $http.post('/api/duplicates/dismiss', { firstId: firstId, secondId: secondId }).then(data, failure);
            },
            merge: function (keepId, removeId, contact) {
                return $http.post('/api/duplicates/merge', { keepId: keepId, removeId: removeId, contact: contact }).then(data, failure);
            }
        };
    }]);
}());
