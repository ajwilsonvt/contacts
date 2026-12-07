// Field-by-field merge: the user picks which contact's value wins for every
// field that differs. Nothing is combined until they confirm.
(function () {
    'use strict';

    var FIELDS = [
        { key: 'name', label: 'Name' },
        { key: 'organization', label: 'Organization' },
        { key: 'phone', label: 'Phone' },
        { key: 'email', label: 'Email' },
        { key: 'notes', label: 'Notes' }
    ];

    angular.module('contactsApp').controller('MergeController', ['ContactsApi', '$routeParams', '$location', '$q', function (ContactsApi, $routeParams, $location, $q) {
        var vm = this;
        vm.fields = FIELDS;
        vm.state = 'loading';
        vm.choice = {};

        $q.all([ContactsApi.get($routeParams.keepId), ContactsApi.get($routeParams.removeId)]).then(function (pair) {
            vm.keep = pair[0];
            vm.remove = pair[1];
            FIELDS.forEach(function (field) {
                vm.choice[field.key] = vm.keep[field.key] ? 'keep' : 'remove';
            });
            vm.tags = unique((vm.keep.tags || []).concat(vm.remove.tags || []));
            vm.state = 'ready';
        }, function (error) {
            vm.error = error.message;
            vm.state = 'error';
        });

        vm.differs = function (field) {
            return (vm.keep[field.key] || '') !== (vm.remove[field.key] || '');
        };

        vm.merged = function () {
            var result = { tags: vm.tags };
            FIELDS.forEach(function (field) {
                result[field.key] = (vm.choice[field.key] === 'keep' ? vm.keep : vm.remove)[field.key] || null;
            });
            return result;
        };

        vm.confirm = function () {
            vm.saving = true;
            ContactsApi.merge(vm.keep.id, vm.remove.id, vm.merged()).then(function () {
                $location.path('/duplicates');
            }, function (error) {
                vm.error = error.message;
                vm.saving = false;
            });
        };

        function unique(items) {
            return items.filter(function (item, index) {
                return items.indexOf(item) === index;
            }).sort();
        }
    }]);
}());
