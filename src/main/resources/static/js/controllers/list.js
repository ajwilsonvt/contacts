(function () {
    'use strict';

    angular.module('contactsApp').controller('ListController', ['ContactsApi', '$timeout', function (ContactsApi, $timeout) {
        var vm = this;
        var pending = null;
        vm.query = '';
        vm.state = 'loading';
        vm.contacts = [];
        vm.duplicateCount = 0;

        vm.load = function () {
            vm.state = 'loading';
            ContactsApi.list(vm.query).then(function (contacts) {
                vm.contacts = contacts;
                vm.state = contacts.length ? 'ready' : 'empty';
            }, function (error) {
                vm.error = error.message;
                vm.state = 'error';
            });
        };

        // Debounced so typing does not send a request per keystroke.
        vm.search = function () {
            if (pending) {
                $timeout.cancel(pending);
            }
            pending = $timeout(vm.load, 250);
        };

        vm.remove = function (contact) {
            if (!window.confirm('Delete ' + contact.name + '? This cannot be undone.')) {
                return;
            }
            ContactsApi.remove(contact.id).then(vm.load, function (error) {
                vm.error = error.message;
                vm.state = 'error';
            });
        };

        vm.load();
        ContactsApi.duplicates().then(function (suggestions) {
            vm.duplicateCount = suggestions.length;
        });
    }]);
}());
